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
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryLifecycle
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

private val HELD: NavigationResult = NavigationResult.Denied(Denial.CONDITION_ACTIVE)

internal class Transitions(private val environment: RouterEnvironment, private val pages: PageRouterImpl) {
    private val routeGuards: RouteGuards = RouteGuards(environment)
    private val leaveGuards: LeaveGuards = LeaveGuards(environment)

    val entries: Entries = Entries(environment)

    val stacks: MutableStateFlow<BackStack> = MutableStateFlow(BackStack.EMPTY)

    val hold: MutableStateFlow<Set<Destination<*, *>>?> = MutableStateFlow(null)

    suspend fun refusalOfLeaving(reason: LeaveReason): NavigationResult? {
        val current = stacks.value.entries
        return leaveGuards.leave(entries = current.asReversed(), reason = reason)
    }

    suspend fun stepped(step: Step, settlement: Settlement): NavigationResult {
        val held = heldOf(destination = step.target.destination, isExempt = step.isExempt)
        if (held != null) return held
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
        val moved = shownWith(entries = current.entries, entry = entry)
        val reordered = current.entries.filterNot { found -> found in moved } + moved
        val forward = current.forwardTargets.takeIf { isTop }.orEmpty()
        val change = Change(
            entries = reordered,
            forward = forward,
            result = NavigationResult.Navigated(entry),
            waiter = step.waiter,
            waited = entry,
        )
        return commit(change = change, settlement = settlement)
    }

    private suspend fun opened(current: BackStack, step: Step, settlement: Settlement): NavigationResult {
        val remaining = remainingOf(entries = current.entries, options = step.options)
        val overflowed = overflowedOf(remaining) ?: return NavigationResult.Denied(Denial.STACK_FULL)
        val admission = routeGuards.admit(target = step.target, kind = step.kind, from = current.top)
        return admission.fold(
            onSuccess = { admitted ->
                val plan = Plan(
                    current = current,
                    remaining = remaining,
                    step = step,
                    admitted = admitted,
                    overflowed = overflowed,
                )
                proceeded(plan = plan, settlement = settlement)
            },
            onFailure = { result ->
                val request = requestOf(current = current, target = step.target, kind = step.kind)
                refused(request = request, result = result)
            },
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
            val reason = reasonOf(plan.step.kind)
            val asked = removed.takeUnless { plan.step.isForced }
            val refusal = asked?.let { found -> leaveGuards.leave(entries = found, reason = reason) }
            refusal ?: entries.opened(target = target, pages = pages).fold(
                onSuccess = { entry ->
                    val change = Change(
                        entries = plan.kept + entry,
                        forward = plan.step.forward,
                        result = plan.resultOf(entry),
                        removed = removed,
                        reason = reason,
                        waiter = plan.step.waiter,
                        overflowed = plan.overflowed,
                    )
                    commit(change = change, settlement = settlement)
                },
                onFailure = { result -> result },
            )
        }
    }

    suspend fun backed(
        current: BackStack,
        index: Int,
        settlement: Settlement,
        passage: Passage = Passage.BACK,
    ): NavigationResult {
        val target = current.entries[index]
        val above = current.entries.drop(index + 1)
        val early = heldOf(destination = target.destination, isExempt = passage.isExempt)
            ?: NavigationResult.Navigated(target).takeIf { above.isEmpty() }
        if (early != null) return early
        val removed = above.asReversed()
        val request = requestOf(current = current, target = target.target, kind = passage.kind)
        return piped(request = request, settlement = settlement) {
            val left = above.map { entry -> entry.target } + current.forwardTargets
            val forward = left.takeUnless { passage.isExempt }.orEmpty()
            val change = Change(
                entries = current.entries.take(index + 1),
                forward = forward.take(Limits.MAX_FORWARD),
                result = NavigationResult.Navigated(target),
                removed = removed,
                reason = passage.reason,
            )
            leaveGuards.leave(entries = removed, reason = passage.reason) ?: commit(change, settlement)
        }
    }

    suspend fun replaced(targets: List<Target>, kind: NavigationKind, settlement: Settlement): NavigationResult {
        val held = targets.firstNotNullOfOrNull { target -> heldOf(destination = target.destination, isExempt = false) }
        if (held != null) return held
        val current = stacks.value
        val admission = when (kind == NavigationKind.Restore) {
            true -> routeGuards.admitPrefix(targets = targets, from = current.top, kind = kind)
            false -> routeGuards.admitAll(targets = targets, from = current.top, kind = kind)
        }
        return admission.fold(
            onSuccess = { admitted ->
                val replacement = Replacement(current = current, admitted = admitted, kind = kind)
                replacedWith(replacement = replacement, settlement = settlement)
            },
            onFailure = { result ->
                val request = requestOf(current = current, target = targets.last(), kind = kind)
                refused(request = request, result = result)
            },
        )
    }

    private suspend fun replacedWith(replacement: Replacement, settlement: Settlement): NavigationResult {
        val current = replacement.current
        val targets = replacement.admitted.map { found -> found.target }
        val isPage = targets.first().destination.presentation == Presentation.Page
        if (!isPage) return NavigationResult.Denied(Denial.NOT_A_PAGE)
        val removed = current.entries.asReversed()
        val request = requestOf(current = current, target = targets.last(), kind = replacement.kind)
        return piped(request = request, settlement = settlement) {
            val refusal = leaveGuards.leave(entries = removed, reason = LeaveReason.Navigate)
            refusal ?: entries.openedAll(targets = targets, pages = pages).fold(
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

    private fun refused(request: NavigationRequest, result: NavigationResult): NavigationResult {
        environment.observer.settled(request = request, result = result)
        return result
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
        val waited = change.waited ?: change.entries.last()
        change.waiter?.let { waiter -> waited.state.addWaiter(waiter) }
        val result = settlement.settle(change.result)
        change.removed.forEach { entry -> entries.close(entry = entry, reason = change.reason) }
        change.overflowed.asReversed().forEach { entry -> entries.close(entry = entry, reason = LeaveReason.Overflow) }
        result
    }

    private fun overflowedOf(remaining: List<Entry>): List<Entry>? {
        val excess = remaining.size - Limits.MAX_STACK_DEPTH + 1
        if (excess <= 0) return emptyList()
        val isDropping = environment.overflow == StackOverflow.DropOldest
        return remaining.subList(fromIndex = 1, toIndex = 1 + excess).takeIf { isDropping }
    }

    suspend fun cut(reason: LeaveReason, isCut: (Entry) -> Boolean) {
        val current = stacks.value.entries
        val index = current.indexOfFirst(isCut)
        if (index < 0) return
        val kept = current.take(index)
        val removed = current.drop(index).asReversed()
        publish(entries = kept, forward = emptyList())
        removed.forEach { entry -> entries.close(entry = entry, reason = reason) }
        when (reason == LeaveReason.Revoked) {
            true -> environment.observer.revoked(removed)
            false -> environment.observer.withdrawn(removed)
        }
        val last = kept.lastOrNull()
        val homes = environment.homes
        val candidates = listOfNotNull(homes.fallback, homes.start.takeIf { last == null })
        val known = candidates.firstOrNull { target -> environment.destinations.isKnown(target.destination) }
        val fallback = known?.takeIf { target -> last == null || !last.target.isSameAs(target) }
        val opened = fallback?.let { target -> entries.opened(target = target, pages = pages) }
        opened?.getOrNull()?.let { entry -> publish(entries = kept + entry, forward = emptyList()) }
    }

    fun publish(entries: List<Entry>, forward: List<Target>) {
        stacks.value = BackStack(entries = entries, forwardTargets = forward)
        entries.forEachIndexed { index, entry ->
            val lifecycle = EntryLifecycle.Inactive.takeIf { index < entries.lastIndex } ?: EntryLifecycle.Active
            entry.state.lifecycle.value = lifecycle
        }
    }

    private fun heldOf(destination: Destination<*, *>, isExempt: Boolean): NavigationResult? {
        val allowed = hold.value ?: return null
        return HELD.takeUnless { isExempt || destination in allowed }
    }

    private fun reasonOf(kind: NavigationKind): LeaveReason =
        LeaveReason.Condition.takeIf { kind == NavigationKind.Condition } ?: LeaveReason.Navigate

    private class Replacement(val current: BackStack, val admitted: List<Admitted>, val kind: NavigationKind)

    private class Plan(
        val current: BackStack,
        val remaining: List<Entry>,
        val step: Step,
        val admitted: Admitted,
        val overflowed: List<Entry>,
    ) {
        val kept: List<Entry> = remaining.filterNot { entry -> overflowed.any { found -> found === entry } }

        fun resultOf(entry: Entry): NavigationResult {
            val origin = admitted.redirectedFrom ?: return NavigationResult.Navigated(entry)
            return NavigationResult.Redirected(entry = entry, from = origin)
        }
    }
}
