/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageHold
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private val UNREFUSED: NavigationResult = NavigationResult.NoHistory

private val INTERRUPTED: Set<NavigationResult> = setOf(NavigationResult.Cancelled, HELD)

internal class PageRouterImpl(private val environment: RouterEnvironment) : TargetRouter {
    private val requests: Requests = Requests(principal = environment.principal, onSuccess = ::revoke)
    private val transitions: Transitions = Transitions(environment = environment, pages = this)
    private val stacks: MutableStateFlow<BackStack> get() = transitions.stacks

    val settles: StateFlow<Long> get() = requests.settles

    override val stack: StateFlow<BackStack> = transitions.stacks.asStateFlow()

    override val confirmation: LeaveConfirmation get() = environment.confirmation

    override val holding: Holding get() = environment.holding
    override val hold: StateFlow<PageHold?> get() = environment.holding.hold

    override suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions,
    ): NavigationResult = submitted(target = knownTargetOf(destination, route), options = options, waiter = null)

    override suspend fun navigate(route: Route, options: NavigationOptions): NavigationResult =
        submitted(target = environment.destinations.targetOf(route), options = options, waiter = null)

    override suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions,
    ): PageResult<T> {
        val waiter = Waiter(key)
        val result = submitted(target = knownTargetOf(destination, route), options = options, waiter = waiter)
        return when (result.isSuccess) {
            true -> waiter.await()
            false -> PageResult.NotOpened(result)
        }
    }

    override suspend fun back(): NavigationResult = requests.submit { settlement ->
        val current = transitions.current()
        val index = current.entries.lastIndex - 1
        when (current.hasBack) {
            true -> transitions.backed(current = current, index = index, settlement = settlement)
            false -> NavigationResult.NoHistory
        }
    }

    override suspend fun backTo(id: EntryId): NavigationResult = requests.submit { settlement ->
        val current = transitions.current()
        val index = current.entries.indexOfFirst { entry -> entry.id == id }
        when (index >= 0) {
            true -> transitions.backed(current = current, index = index, settlement = settlement)
            false -> NavigationResult.NotFound
        }
    }

    override suspend fun forward(): NavigationResult = requests.submit { settlement ->
        val current = transitions.current()
        val next = current.forwardTargets.firstOrNull()
        val step = next?.let { target ->
            val rest = current.forwardTargets.drop(1)
            Step(target = target, options = NavigationOptions.DEFAULT, kind = NavigationKind.Forward, forward = rest)
        }
        step?.let { found -> transitions.stepped(step = found, settlement = settlement) } ?: NavigationResult.NoHistory
    }

    override suspend fun setStack(routes: List<Route>): NavigationResult {
        require(routes.isNotEmpty()) { "A stack needs at least one route" }
        if (routes.size > Limits.MAX_STACK_DEPTH) return NavigationResult.Denied(Denial.STACK_FULL)
        val targets = routes.mapNotNull { route -> environment.destinations.targetOf(route) }
        return when (targets.size == routes.size) {
            true -> replace(targets = targets, kind = NavigationKind.Navigate)
            false -> NavigationResult.NotFound
        }
    }

    override suspend fun replace(targets: List<Target>, kind: NavigationKind): NavigationResult =
        replace(kind = kind, wishes = targets.map { target -> Wish(target) })

    suspend fun replace(kind: NavigationKind, wishes: List<Wish>): NavigationResult =
        requests.submit { settlement -> transitions.replaced(wishes = wishes, kind = kind, settlement = settlement) }

    override suspend fun navigateTo(
        target: Target,
        options: NavigationOptions,
        kind: NavigationKind,
    ): NavigationResult {
        val known = target.takeIf { found -> environment.destinations.isKnown(found.destination) }
        val found = known ?: return NavigationResult.NotFound
        val step = Step(target = found, options = options, kind = kind)
        return requests.submit { settlement -> transitions.stepped(step = step, settlement = settlement) }
    }

    suspend fun enter(target: Target, condition: RedirectCondition): NavigationResult {
        val step = Step(
            target = target,
            options = NavigationOptions(launch = condition.launch),
            kind = NavigationKind.Condition,
            isExempt = true,
            isForced = condition.isForced,
            onShown = { before, entry ->
                environment.holding.engage(Engaged(condition = condition, entry = entry, before = before))
            },
        )
        return when (condition.isForced) {
            true -> requests.forced { settlement -> transitions.stepped(step = step, settlement = settlement) }
            false -> requests.conditioned { settlement -> transitions.stepped(step = step, settlement = settlement) }
        }
    }

    suspend fun comeBack(comeback: Comeback): Boolean {
        val before = settles.value
        val result = requests.conditioned { settlement ->
            transitions.cameBack(comeback = comeback, settlement = settlement)
        }
        val isInterrupted = result in INTERRUPTED && settles.value != before
        val isLater = isInterrupted || result == NavigationResult.Busy
        val isRefused = !isLater && !result.isSuccess
        if (isRefused) requests.force { transitions.uncover(comeback) }
        return !isLater
    }

    fun interrupt() {
        requests.interrupt(HELD)
    }

    fun tidy() {
        requests.interruptStale()
        transitions.tidy()
        nested().forEach { router -> router.tidy() }
    }

    suspend fun refill() {
        if (transitions.isVacant) {
            requests.inOrder { transitions.refill() }
        }
        nested().forEach { router -> router.refill() }
    }

    suspend fun asked(reason: LeaveReason): NavigationResult? {
        val result = requests.submit { _ -> transitions.refusalOfLeaving(reason) ?: UNREFUSED }
        return result.takeUnless { found -> found === UNREFUSED }
    }

    suspend fun seed(target: Target?, start: Target): Throwable? {
        val created = target?.let { found -> transitions.entries.create(admitted = Admitted(found), pages = this) }
        created?.onSuccess { entry -> transitions.publish(entries = listOf(entry), forward = emptyList()) }
        if (target == null) transitions.vacate(listOf(start))
        return created?.exceptionOrNull()
    }

    suspend fun closeAll(reason: LeaveReason) {
        requests.close {
            val current = stacks.value
            stacks.value = BackStack.EMPTY
            current.entries.asReversed().forEach { entry -> transitions.entries.close(entry = entry, reason = reason) }
        }
    }

    suspend fun revoke() {
        cut(LeaveReason.Revoked) { entry -> entry.isRevokedFor(environment.principal.value) }
    }

    suspend fun withdraw() {
        tidy()
        cut(LeaveReason.Withdrawn) { entry -> entry.isWithdrawnFrom(environment.destinations) }
    }

    override fun toString(): String = "PageRouter(${stacks.value})"

    private fun <R : Route> knownTargetOf(destination: Destination<R, *>, route: R): Target? {
        val isKnown = environment.destinations.isKnown(destination)
        return destination.targetOf(route).takeIf { isKnown }
    }

    private suspend fun cut(reason: LeaveReason, isCut: (Entry) -> Boolean) {
        if (stacks.value.entries.none(isCut)) return
        requests.force { transitions.cut(reason = reason, isCut = isCut) }
        requests.count()
    }

    private fun nested(): List<PageRouterImpl> = stacks.value.entries.flatMap { entry ->
        entry.state.sections.value
            ?.nested
            .orEmpty()
    }

    private suspend fun submitted(target: Target?, options: NavigationOptions, waiter: Waiter<*>?): NavigationResult {
        val found = target ?: return NavigationResult.NotFound
        val step = Step(target = found, options = options, kind = NavigationKind.Navigate, waiter = waiter)
        return requests.submit { settlement -> transitions.stepped(step = step, settlement = settlement) }
    }
}
