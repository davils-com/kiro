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

package com.davils.kiro.application.core.navigation.stack.internal

import com.davils.kiro.application.core.navigation.Limits
import com.davils.kiro.application.core.navigation.guard.Denial
import com.davils.kiro.application.core.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.core.navigation.guard.LeaveReason
import com.davils.kiro.application.core.navigation.guard.NavigationKind
import com.davils.kiro.application.core.navigation.guard.NavigationRequest
import com.davils.kiro.application.core.navigation.route.Destination
import com.davils.kiro.application.core.navigation.route.Presentation
import com.davils.kiro.application.core.navigation.route.Route
import com.davils.kiro.application.core.navigation.stack.BackStack
import com.davils.kiro.application.core.navigation.stack.Entry
import com.davils.kiro.application.core.navigation.stack.EntryId
import com.davils.kiro.application.core.navigation.stack.EntryLifecycle
import com.davils.kiro.application.core.navigation.stack.NavigationOptions
import com.davils.kiro.application.core.navigation.stack.NavigationResult
import com.davils.kiro.application.core.navigation.stack.NavigationStage
import com.davils.kiro.application.core.navigation.stack.PageResult
import com.davils.kiro.application.core.navigation.stack.PageRouter
import com.davils.kiro.application.core.navigation.stack.ResultKey
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

internal class PageRouterImpl(private val environment: RouterEnvironment) : PageRouter {
    private val stacks: MutableStateFlow<BackStack> = MutableStateFlow(BackStack.EMPTY)
    private val queue: RequestQueue = RequestQueue()
    private val routeGuards: RouteGuards = RouteGuards(environment)
    private val leaveGuards: LeaveGuards = LeaveGuards(environment)
    private val entries: Entries = Entries(environment)

    override val stack: StateFlow<BackStack> = stacks.asStateFlow()

    override val confirmation: LeaveConfirmation get() = environment.confirmation

    override suspend fun <R : Route> navigate(
        destination: Destination<R, *>,
        route: R,
        options: NavigationOptions,
    ): NavigationResult = submitted(target = destination.targetOf(route), options = options, waiter = null)

    override suspend fun navigate(route: Route, options: NavigationOptions): NavigationResult =
        submitted(target = environment.destinations.targetOf(route), options = options, waiter = null)

    override suspend fun <R : Route, T : Any> navigateForResult(
        destination: Destination<R, *>,
        route: R,
        key: ResultKey<T>,
        options: NavigationOptions,
    ): PageResult<T> {
        val waiter = Waiter(key)
        val result = submitted(target = destination.targetOf(route), options = options, waiter = waiter)
        return when (result.isSuccess) {
            true -> waiter.await()
            false -> PageResult.NotOpened(result)
        }
    }

    override suspend fun back(): NavigationResult = queue.submit { settlement ->
        val current = stacks.value
        when (current.hasBack) {
            true -> backed(current = current, index = current.entries.lastIndex - 1, settlement = settlement)
            false -> NavigationResult.NoHistory
        }
    }

    override suspend fun backTo(id: EntryId): NavigationResult = queue.submit { settlement ->
        val current = stacks.value
        val index = current.entries.indexOfFirst { entry -> entry.id == id }
        when (index >= 0) {
            true -> backed(current = current, index = index, settlement = settlement)
            false -> NavigationResult.NotFound
        }
    }

    override suspend fun forward(): NavigationResult = queue.submit { settlement ->
        val current = stacks.value
        val next = current.forwardTargets.firstOrNull()
        val step = next?.let { target ->
            val rest = current.forwardTargets.drop(1)
            Step(target = target, options = NavigationOptions.DEFAULT, kind = NavigationKind.Forward, forward = rest)
        }
        step?.let { found -> stepped(step = found, settlement = settlement) } ?: NavigationResult.NoHistory
    }

    override suspend fun setStack(routes: List<Route>): NavigationResult {
        require(routes.isNotEmpty()) { "A stack needs at least one route" }
        if (routes.size > Limits.MAX_STACK_DEPTH) return NavigationResult.Denied(Denial.STACK_FULL)
        val targets = routes.mapNotNull { route -> environment.destinations.targetOf(route) }
        return when (targets.size == routes.size) {
            true -> queue.submit { settlement -> replaced(targets = targets, settlement = settlement) }
            false -> NavigationResult.NotFound
        }
    }

    suspend fun seed(target: Target): Throwable? {
        val created = entries.create(target = target, pages = this)
        created.onSuccess { entry -> publish(entries = listOf(entry), forward = emptyList()) }
        return created.exceptionOrNull()
    }

    suspend fun closeAll(reason: LeaveReason) {
        queue.force {
            val current = stacks.value
            stacks.value = BackStack.EMPTY
            current.entries.asReversed().forEach { entry -> entries.close(entry = entry, reason = reason) }
        }
    }

    suspend fun revoke() {
        val isAnyRevoked = stacks.value.entries.any { entry -> entry.isRevokedFor(environment.principal.value) }
        if (isAnyRevoked) queue.force { cutRevoked() }
    }

    override fun toString(): String = "PageRouter(${stacks.value})"

    private suspend fun submitted(target: Target?, options: NavigationOptions, waiter: Waiter<*>?): NavigationResult {
        val found = target ?: return NavigationResult.NotFound
        val step = Step(target = found, options = options, kind = NavigationKind.Navigate, waiter = waiter)
        return queue.submit { settlement -> stepped(step = step, settlement = settlement) }
    }

    private suspend fun stepped(step: Step, settlement: Settlement): NavigationResult {
        val current = stacks.value
        val reached = reachedOf(entries = current.entries, step = step)
        val moved = reached?.let { entry ->
            broughtToFront(current = current, entry = entry, step = step, settlement = settlement)
        }
        return moved ?: opened(current = current, step = step, settlement = settlement)
    }

    private suspend fun broughtToFront(
        current: BackStack,
        entry: Entry,
        step: Step,
        settlement: Settlement,
    ): NavigationResult {
        val isTop = entry === current.top
        val reordered = current.entries.filterNot { found -> found === entry } + entry
        val forward = current.forwardTargets.takeIf { isTop }.orEmpty()
        val change = Change(
            entries = reordered,
            forward = forward,
            result = NavigationResult.Navigated(entry),
            waiter = step.waiter,
        )
        return commit(change = change, settlement = settlement)
    }

    private suspend fun opened(current: BackStack, step: Step, settlement: Settlement): NavigationResult {
        val remaining = remainingOf(entries = current.entries, options = step.options)
        if (remaining.size >= Limits.MAX_STACK_DEPTH) return NavigationResult.Denied(Denial.STACK_FULL)
        val admission = routeGuards.admit(target = step.target, kind = step.kind, from = current.top)
        return admission.fold(
            onSuccess = { admitted ->
                val plan = Plan(current = current, remaining = remaining, step = step, admitted = admitted)
                proceeded(plan = plan, settlement = settlement)
            },
            onFailure = { result -> result },
        )
    }

    private suspend fun proceeded(plan: Plan, settlement: Settlement): NavigationResult {
        val target = plan.admitted.target
        val isPage = plan.remaining.isNotEmpty() || target.destination.presentation == Presentation.Page
        if (!isPage) return NavigationResult.Denied(Denial.NOT_A_PAGE)
        val current = plan.current.entries
        val removed = current.drop(plan.remaining.size).asReversed()
        val request = requestOf(current = plan.current, target = target, kind = plan.step.kind)
        return piped(request = request, settlement = settlement) {
            val refusal = leaveGuards.leave(entries = removed, reason = LeaveReason.Navigate)
            refusal ?: entries.opened(target = target, pages = this@PageRouterImpl).fold(
                onSuccess = { entry ->
                    val change = Change(
                        entries = plan.remaining + entry,
                        forward = plan.step.forward,
                        result = plan.resultOf(entry),
                        removed = removed,
                        waiter = plan.step.waiter,
                    )
                    commit(change = change, settlement = settlement)
                },
                onFailure = { result -> result },
            )
        }
    }

    private suspend fun backed(current: BackStack, index: Int, settlement: Settlement): NavigationResult {
        val target = current.entries[index]
        val above = current.entries.drop(index + 1)
        if (above.isEmpty()) return NavigationResult.Navigated(target)
        val removed = above.asReversed()
        val request = requestOf(current = current, target = target.target, kind = NavigationKind.Back)
        return piped(request = request, settlement = settlement) {
            val forward = above.map { entry -> entry.target } + current.forwardTargets
            val change = Change(
                entries = current.entries.take(index + 1),
                forward = forward.take(Limits.MAX_FORWARD),
                result = NavigationResult.Navigated(target),
                removed = removed,
                reason = LeaveReason.Back,
            )
            leaveGuards.leave(entries = removed, reason = LeaveReason.Back) ?: commit(change, settlement)
        }
    }

    private suspend fun replaced(targets: List<Target>, settlement: Settlement): NavigationResult {
        val current = stacks.value
        val admission = routeGuards.admitAll(targets = targets, from = current.top)
        return admission.fold(
            onSuccess = { admitted -> replacedWith(current = current, admitted = admitted, settlement = settlement) },
            onFailure = { result -> result },
        )
    }

    private suspend fun replacedWith(
        current: BackStack,
        admitted: List<Admitted>,
        settlement: Settlement,
    ): NavigationResult {
        val targets = admitted.map { found -> found.target }
        val isPage = targets.first().destination.presentation == Presentation.Page
        if (!isPage) return NavigationResult.Denied(Denial.NOT_A_PAGE)
        val removed = current.entries.asReversed()
        val request = requestOf(current = current, target = targets.last(), kind = NavigationKind.Navigate)
        return piped(request = request, settlement = settlement) {
            val refusal = leaveGuards.leave(entries = removed, reason = LeaveReason.Navigate)
            refusal ?: entries.openedAll(targets = targets, pages = this@PageRouterImpl).fold(
                onSuccess = { created ->
                    val change = Change(
                        entries = created,
                        forward = emptyList(),
                        result = NavigationResult.Navigated(created.last()),
                        removed = removed,
                    )
                    commit(change = change, settlement = settlement)
                },
                onFailure = { result -> result },
            )
        }
    }

    private suspend fun piped(
        request: NavigationRequest,
        settlement: Settlement,
        proceed: suspend () -> NavigationResult,
    ): NavigationResult {
        val once = Once(settlement = settlement, proceed = proceed)
        val executed = attempted { environment.pipeline.execute(request) { once.run() } }
        val failed = executed.exceptionOrNull()?.let { cause ->
            NavigationResult.Failed(stage = NavigationStage.Pipeline, cause = cause)
        }
        val result = settlement.result ?: failed ?: executed.getOrNull() ?: NavigationResult.Cancelled
        environment.observer.settled(request = request, result = result)
        return result
    }

    private suspend fun commit(change: Change, settlement: Settlement): NavigationResult = withContext(NonCancellable) {
        publish(entries = change.entries, forward = change.forward)
        val top = change.entries.last()
        change.waiter?.let { waiter -> top.state.addWaiter(waiter) }
        val result = settlement.settle(change.result)
        change.removed.forEach { entry -> entries.close(entry = entry, reason = change.reason) }
        result
    }

    private suspend fun cutRevoked() {
        val current = stacks.value.entries
        val principal = environment.principal.value
        val index = current.indexOfFirst { entry -> entry.isRevokedFor(principal) }
        if (index < 0) return
        val kept = current.take(index)
        val removed = current.drop(index).asReversed()
        publish(entries = kept, forward = emptyList())
        removed.forEach { entry -> entries.close(entry = entry, reason = LeaveReason.Revoked) }
        environment.observer.revoked(removed)
        val last = kept.lastOrNull()
        val fallback = environment.fallback?.takeIf { target -> last == null || !last.target.isSameAs(target) }
        val opened = fallback?.let { target -> entries.opened(target = target, pages = this) }
        opened?.getOrNull()?.let { entry -> publish(entries = kept + entry, forward = emptyList()) }
    }

    private fun publish(entries: List<Entry>, forward: List<Target>) {
        stacks.value = BackStack(entries = entries, forwardTargets = forward)
        entries.forEachIndexed { index, entry ->
            val lifecycle = EntryLifecycle.Inactive.takeIf { index < entries.lastIndex } ?: EntryLifecycle.Active
            entry.state.lifecycle.value = lifecycle
        }
    }

    private class Plan(val current: BackStack, val remaining: List<Entry>, val step: Step, val admitted: Admitted) {
        fun resultOf(entry: Entry): NavigationResult {
            val origin = admitted.redirectedFrom ?: return NavigationResult.Navigated(entry)
            return NavigationResult.Redirected(entry = entry, from = origin)
        }
    }
}
