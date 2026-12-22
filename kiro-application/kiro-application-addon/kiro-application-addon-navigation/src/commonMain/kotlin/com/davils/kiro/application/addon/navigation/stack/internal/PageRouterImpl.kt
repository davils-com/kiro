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
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private val UNREFUSED: NavigationResult = NavigationResult.NoHistory

internal class PageRouterImpl(private val environment: RouterEnvironment) : PageRouter {
    private val queue: RequestQueue = RequestQueue()
    private val transitions: Transitions = Transitions(environment = environment, pages = this)
    private val stacks: MutableStateFlow<BackStack> get() = transitions.stacks
    private val settled: MutableStateFlow<Long> = MutableStateFlow(0L)

    val settles: StateFlow<Long> = settled.asStateFlow()

    override val stack: StateFlow<BackStack> = transitions.stacks.asStateFlow()

    override val confirmation: LeaveConfirmation get() = environment.confirmation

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

    override suspend fun back(): NavigationResult = submit { settlement ->
        val current = stacks.value
        val index = current.entries.lastIndex - 1
        when (current.hasBack) {
            true -> transitions.backed(current = current, index = index, settlement = settlement)
            false -> NavigationResult.NoHistory
        }
    }

    override suspend fun backTo(id: EntryId): NavigationResult = backedTo(id = id, passage = Passage.BACK)

    override suspend fun forward(): NavigationResult = submit { settlement ->
        val current = stacks.value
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

    suspend fun replace(targets: List<Target>, kind: NavigationKind): NavigationResult =
        submit { settlement -> transitions.replaced(targets = targets, kind = kind, settlement = settlement) }

    suspend fun navigateTo(target: Target, options: NavigationOptions, kind: NavigationKind): NavigationResult {
        val known = target.takeIf { found -> environment.destinations.isKnown(found.destination) }
        val found = known ?: return NavigationResult.NotFound
        val isExempt = kind == NavigationKind.Condition
        val step = Step(target = found, options = options, kind = kind, isExempt = isExempt)
        return submit { settlement -> transitions.stepped(step = step, settlement = settlement) }
    }

    suspend fun forceTo(target: Target, options: NavigationOptions): NavigationResult {
        val settlement = Settlement()
        val kind = NavigationKind.Condition
        val step = Step(target = target, options = options, kind = kind, isExempt = true, isForced = true)
        queue.force { val _ = settlement.settle(transitions.stepped(step = step, settlement = settlement)) }
        return settlement.result ?: NavigationResult.Cancelled
    }

    suspend fun returnTo(id: EntryId): NavigationResult = backedTo(id = id, passage = Passage.CONDITION)

    fun hold(destinations: Set<Destination<*, *>>?) {
        transitions.hold.value = destinations
    }

    suspend fun asked(reason: LeaveReason): NavigationResult? {
        val result = submit { _ -> transitions.refusalOfLeaving(reason) ?: UNREFUSED }
        return result.takeUnless { found -> found === UNREFUSED }
    }

    suspend fun seed(target: Target): Throwable? {
        val created = transitions.entries.create(target = target, pages = this)
        created.onSuccess { entry -> transitions.publish(entries = listOf(entry), forward = emptyList()) }
        return created.exceptionOrNull()
    }

    suspend fun closeAll(reason: LeaveReason) {
        queue.force {
            val current = stacks.value
            stacks.value = BackStack.EMPTY
            current.entries.asReversed().forEach { entry -> transitions.entries.close(entry = entry, reason = reason) }
        }
    }

    suspend fun revoke() {
        val isAnyRevoked = stacks.value.entries.any { entry -> entry.isRevokedFor(environment.principal.value) }
        if (isAnyRevoked) {
            queue.force {
                transitions.cut(LeaveReason.Revoked) { entry -> entry.isRevokedFor(environment.principal.value) }
            }
        }
    }

    suspend fun withdraw() {
        val lookup = environment.destinations
        val isAnyWithdrawn = stacks.value.entries.any { entry -> entry.isWithdrawnFrom(lookup) }
        if (isAnyWithdrawn) {
            queue.force {
                transitions.cut(LeaveReason.Withdrawn) { entry ->
                    entry.isWithdrawnFrom(
                        lookup,
                    )
                }
            }
        }
    }

    override fun toString(): String = "PageRouter(${stacks.value})"

    private fun <R : Route> knownTargetOf(destination: Destination<R, *>, route: R): Target? {
        val isKnown = environment.destinations.isKnown(destination)
        return destination.targetOf(route).takeIf { isKnown }
    }

    private suspend fun backedTo(id: EntryId, passage: Passage): NavigationResult = submit { settlement ->
        val current = stacks.value
        val index = current.entries.indexOfFirst { entry -> entry.id == id }
        when (index >= 0) {
            true -> transitions.backed(current = current, index = index, settlement = settlement, passage = passage)
            false -> NavigationResult.NotFound
        }
    }

    private suspend fun submit(work: suspend (Settlement) -> NavigationResult): NavigationResult {
        val result = queue.submit(work)
        if (result.isSuccess) revoke()
        settled.update { count -> count + 1 }
        return result
    }

    private suspend fun submitted(target: Target?, options: NavigationOptions, waiter: Waiter<*>?): NavigationResult {
        val found = target ?: return NavigationResult.NotFound
        val step = Step(target = found, options = options, kind = NavigationKind.Navigate, waiter = waiter)
        return submit { settlement -> transitions.stepped(step = step, settlement = settlement) }
    }
}
