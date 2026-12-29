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
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryLifecycle
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

internal class Transitions(private val environment: RouterEnvironment, pages: PageRouterImpl) {
    private val leaveGuards: LeaveGuards = LeaveGuards(environment)

    val entries: Entries = Entries(environment)

    private val admissions: Admissions = Admissions(environment = environment, entries = entries, pages = pages)

    val stacks: MutableStateFlow<BackStack> = MutableStateFlow(BackStack.EMPTY)

    private val vacancy: MutableStateFlow<List<Wish>> = MutableStateFlow(emptyList())

    val isVacant: Boolean get() = stacks.value.entries.isEmpty() && vacancy.value.isNotEmpty()

    fun current(): BackStack = tidied(stacks.value)

    fun tidy() {
        stacks.update(::tidied)
    }

    fun vacate(starts: List<Target>) {
        vacancy.value = starts.map { target -> Wish(target) }
    }

    suspend fun refill() {
        if (isVacant) reopened(kept = emptyList(), wishes = vacancy.value)
    }

    suspend fun refusalOfLeaving(reason: LeaveReason): NavigationResult? {
        val current = stacks.value.entries
        return leaveGuards.leave(entries = current.asReversed(), reason = reason)
    }

    suspend fun stepped(step: Step, settlement: Settlement): NavigationResult {
        val held = admissions.heldOf(destination = step.target.destination, isExempt = step.isExempt)
        if (held != null) return held
        val current = current()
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
        val covered = current.page.takeUnless { page -> page === entry }
        val refusal = covered?.let { page -> leaveGuards.cover(page = page, target = step.target) }
        if (refusal != null) return refusal
        val moved = shownWith(entries = current.entries, entry = entry)
        val reordered = current.entries.filterNot { found -> found in moved } + moved
        val forward = current.forwardTargets.takeIf { isTop }.orEmpty()
        val change = Change(
            entries = reordered,
            forward = forward,
            result = NavigationResult.Navigated(entry),
            waiter = step.waiter,
            waited = entry,
            onCommit = { step.onShown(current, entry) },
        )
        return commit(change = change, settlement = settlement)
    }

    private suspend fun opened(current: BackStack, step: Step, settlement: Settlement): NavigationResult {
        val remaining = remainingOf(entries = current.entries, options = step.options)
        val overflowed = overflowedOf(remaining) ?: return NavigationResult.Denied(Denial.STACK_FULL)
        val person = environment.principal.value
        val wish = Wish(target = step.target, isExempt = step.isExempt)
        return admissions.admit(wish = wish, kind = step.kind, from = current.top).fold(
            onSuccess = { admitted ->
                val plan = Plan(
                    admission = Admission(
                        admitted = listOf(admitted),
                        person = person,
                        from = current.top,
                        kind = step.kind,
                    ),
                    current = current,
                    remaining = remaining,
                    step = step,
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
            val covered = plan.covered.takeUnless { plan.step.isForced }
            val refusal = asked?.let { found -> leaveGuards.leave(entries = found, reason = reason) }
                ?: covered?.let { page -> leaveGuards.cover(page = page, target = target) }
            refusal ?: admissions.createdOf(plan.admission).fold(
                onSuccess = { created ->
                    val entry = created.single()
                    val change = Change(
                        entries = plan.kept + entry,
                        forward = plan.step.forward,
                        result = plan.resultOf(entry),
                        removed = removed,
                        reason = reason,
                        waiter = plan.step.waiter,
                        overflowed = plan.overflowed,
                        onCommit = { plan.step.onShown(plan.current, entry) },
                    )
                    commit(change = change, settlement = settlement)
                },
                onFailure = { result -> result },
            )
        }
    }

    suspend fun backed(current: BackStack, index: Int, settlement: Settlement): NavigationResult {
        val target = current.entries[index]
        val above = current.entries.drop(index + 1)
        val early = admissions.heldOf(destination = target.destination, isExempt = false)
            ?: NavigationResult.Navigated(target).takeIf { above.isEmpty() }
        if (early != null) return early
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
            leaveGuards.leave(entries = removed, reason = LeaveReason.Back)
                ?: admissions.heldOf(destination = target.destination, isExempt = false)
                ?: commit(change = change, settlement = settlement)
        }
    }

    suspend fun cameBack(comeback: Comeback, settlement: Settlement): NavigationResult {
        val current = stacks.value
        val kept = comeback.keptOf(current.entries).orEmpty()
        val removed = current.entries.drop(kept.size).asReversed()
        val target = kept.lastOrNull()
        val early = target?.let { entry -> NavigationResult.Navigated(entry).takeIf { removed.isEmpty() } }
        if (target == null || early != null) return early ?: NavigationResult.NotFound
        val request = requestOf(current = current, target = target.target, kind = NavigationKind.Condition)
        return piped(request = request, settlement = settlement) {
            val change = Change(
                entries = kept,
                forward = emptyList(),
                result = NavigationResult.Navigated(target),
                removed = removed,
                reason = LeaveReason.Condition,
            )
            val asked = removed.filterNot(comeback::isCover)
            leaveGuards.leave(entries = asked, reason = LeaveReason.Condition)
                ?: commit(change = change, settlement = settlement)
        }
    }

    suspend fun uncover(comeback: Comeback) {
        val current = stacks.value.entries
        val isReplaceable = vacancy.value.isNotEmpty() && current.all(comeback::isCover)
        val kept = comeback.keptOf(current) ?: emptyList<Entry>().takeIf { isReplaceable } ?: return
        val removed = current.drop(kept.size).filter(comeback::isCover)
        if (removed.isEmpty()) return
        publish(entries = current - removed.toSet(), forward = emptyList())
        removed.asReversed().forEach { entry -> entries.close(entry = entry, reason = LeaveReason.Condition) }
        refill()
    }

    suspend fun replaced(wishes: List<Wish>, kind: NavigationKind, settlement: Settlement): NavigationResult {
        val held = wishes.firstNotNullOfOrNull { wish ->
            admissions.heldOf(destination = wish.target.destination, isExempt = wish.isExempt)
        }
        if (held != null) return held
        val current = current()
        val person = environment.principal.value
        return admissions.admittedOf(wishes = wishes, from = current.top, kind = kind).fold(
            onSuccess = { admitted ->
                val admission = Admission(admitted = admitted, person = person, from = current.top, kind = kind)
                val replacement = Replacement(current = current, admission = admission)
                replacedWith(replacement = replacement, settlement = settlement)
            },
            onFailure = { result ->
                val request = requestOf(current = current, target = wishes.last().target, kind = kind)
                refused(request = request, result = result)
            },
        )
    }

    private suspend fun replacedWith(replacement: Replacement, settlement: Settlement): NavigationResult {
        val current = replacement.current
        val targets = replacement.admission.admitted.map { found -> found.target }
        val isPage = targets.first().destination.presentation == Presentation.Page
        if (!isPage) return NavigationResult.Denied(Denial.NOT_A_PAGE)
        val removed = current.entries.asReversed()
        val request = requestOf(current = current, target = targets.last(), kind = replacement.admission.kind)
        return piped(request = request, settlement = settlement) {
            val refusal = leaveGuards.leave(entries = removed, reason = LeaveReason.Navigate)
            refusal ?: admissions.createdOf(replacement.admission).fold(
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
        change.onCommit()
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
        val homes = environment.homes
        val candidates = listOfNotNull(homes.fallback, homes.start.takeIf { kept.isEmpty() })
        val isExempt = !environment.holding.isCovering(kept)
        val wishes = candidates.map { target -> Wish(target = target, isExempt = isExempt) }
        vacancy.value = wishes.takeIf { kept.isEmpty() }.orEmpty()
        reopened(kept = kept, wishes = wishes)
    }

    private suspend fun reopened(kept: List<Entry>, wishes: List<Wish>) {
        val last = kept.lastOrNull()
        val known = wishes.filter { wish -> environment.destinations.isKnown(wish.target.destination) }
        val wanted = known.firstOrNull()?.run { target }
        val isThere = last != null && wanted?.isSameAs(last.target) == true
        if (isThere) return
        val entry = known.firstNotNullOfOrNull { wish -> reopenedOf(wish = wish, from = last) } ?: return
        publish(entries = kept + entry, forward = emptyList())
    }

    private suspend fun reopenedOf(wish: Wish, from: Entry?): Entry? {
        val kind = NavigationKind.Navigate
        val opened = when (val admission = admissions.admit(wish = wish, kind = kind, from = from)) {
            is Outcome.Failure -> admission
            is Outcome.Success -> admissions.openedOf(listOf(admission.value).filter(::isPage))
        }
        val request = NavigationRequest(
            from = from,
            to = wish.target.route,
            destination = wish.target.destination,
            kind = kind,
        )
        opened.fold(
            onSuccess = { _ -> },
            onFailure = { result -> environment.observer.settled(request = request, result = result) },
        )
        return opened.getOrNull()?.singleOrNull()
    }

    private fun isPage(admitted: Admitted): Boolean = admitted.target.destination.presentation == Presentation.Page

    fun publish(entries: List<Entry>, forward: List<Target>) {
        stacks.value = BackStack(entries = entries, forwardTargets = forward, owner = environment.principal.value)
        entries.forEachIndexed { index, entry ->
            val lifecycle = EntryLifecycle.Inactive.takeIf { index < entries.lastIndex } ?: EntryLifecycle.Active
            entry.state.lifecycle.value = lifecycle
        }
    }

    private fun tidied(stack: BackStack): BackStack {
        val isReplaced = stack.owner.isReplacedBy(environment.principal.value)
        val kept = stack.forwardTargets.filter { target ->
            !isReplaced && environment.destinations.isKnown(target.destination)
        }
        val tidy = BackStack(entries = stack.entries, forwardTargets = kept, owner = stack.owner)
        return stack.takeIf { kept.size == stack.forwardTargets.size } ?: tidy
    }

    private fun reasonOf(kind: NavigationKind): LeaveReason =
        LeaveReason.Condition.takeIf { kind == NavigationKind.Condition } ?: LeaveReason.Navigate

    private class Replacement(val current: BackStack, val admission: Admission)

    private class Plan(
        val admission: Admission,
        val current: BackStack,
        val remaining: List<Entry>,
        val step: Step,
        val overflowed: List<Entry>,
    ) {
        val admitted: Admitted = admission.admitted.single()

        val kept: List<Entry> = remaining.filterNot { entry -> overflowed.any { found -> found === entry } }

        val covered: Entry? = current.page?.takeIf { page -> remaining.any { entry -> entry === page } }

        fun resultOf(entry: Entry): NavigationResult {
            val origin = admitted.redirectedFrom ?: return NavigationResult.Navigated(entry)
            return NavigationResult.Redirected(entry = entry, from = origin)
        }
    }
}
