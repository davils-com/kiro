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

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

internal class ConditionWatcher(
    private val router: PageRouterImpl,
    private val environment: RouterEnvironment,
    private val fixed: List<RedirectCondition>,
) {
    private val values: MutableStateFlow<Map<RedirectCondition, Boolean>> = MutableStateFlow(emptyMap())
    private val watched: MutableStateFlow<Set<RedirectCondition>> = MutableStateFlow(emptySet())
    private val chain: MutableStateFlow<List<Engaged>> = MutableStateFlow(emptyList())
    private val start: MutableStateFlow<EntryId?> = MutableStateFlow(null)
    private val attempt: MutableStateFlow<Attempt?> = MutableStateFlow(null)
    private val wake: Channel<Unit> = Channel(Channel.CONFLATED)

    val origin: EntryId? get() = start.value.takeIf { chain.value.isNotEmpty() }

    fun start() {
        val scope = environment.scope
        fixed.forEach(::watch)
        scope.launch { wake.receiveAsFlow().collect { _ -> reconcile() } }
        scope.launch { router.stack.collect(::followed) }
        scope.launch { router.settles.collect { _ -> wakeUp() } }
    }

    private fun followed(stack: BackStack) {
        stack.page?.run { destination.conditions.forEach(::watch) }
        wakeUp()
    }

    private fun watch(condition: RedirectCondition) {
        val before = watched.getAndUpdate { found -> found + condition }
        if (condition in before) return
        val flow: Flow<Boolean> = condition.condition
        val contained = flow.catch { cause ->
            environment.observer.conditionFailed(cause)
            emit(false)
        }
        environment.scope.launch {
            contained.collect { value ->
                values.update { found -> found + (condition to value) }
                wakeUp()
            }
        }
    }

    private fun wakeUp() {
        val _ = wake.trySend(Unit)
    }

    private suspend fun reconcile() {
        dropLost()
        val desired = desired()
        val engaged = chain.value
        val kept = engaged.dropLastWhile { found -> found.condition !== desired && !isActive(found.condition) }
        val isShown = desired != null && desired === kept.lastOrNull()?.condition
        if (desired == null) attempt.value = null
        when {
            kept.isEmpty() -> {
                released(engaged)
                desired?.let { found -> entered(found) }
            }

            kept.size < engaged.size -> {
                handedBack(kept = kept, engaged = engaged)
            }

            !isShown -> {
                desired?.let { found -> entered(found) }
            }
        }
    }

    private fun dropLost() {
        val stack = router.stack.value
        val lost = chain.value.filter { found ->
            val isGone = stack.entries.none { entry -> entry.id == found.entry }
            val isOutside = holdOf(found)?.let { allowed -> stack.page?.destination !in allowed } == true
            isGone && isOutside
        }
        if (lost.isEmpty()) return
        val kept = chain.updateAndGet { found -> found - lost.toSet() }
        router.hold(kept.lastOrNull()?.let(::holdOf))
        left(lost)
    }

    private fun isActive(condition: RedirectCondition): Boolean = values.value[condition] == true

    private fun desired(): RedirectCondition? {
        val engaged = chain.value.map { found -> found.condition }
        val page = router.stack.value.page
            ?.destination
        val scoped = page?.conditions.orEmpty()
        val candidates = fixed + engaged + scoped
        return candidates.firstOrNull(::isActive)
    }

    private suspend fun released(engaged: List<Engaged>) {
        if (engaged.isEmpty()) return
        router.hold(null)
        chain.value = emptyList()
        val origin = start.getAndUpdate { _ -> null }
        val isReturning = engaged.last().condition.isReturning
        if (isReturning && origin != null) {
            val _ = router.returnTo(origin)
        }
        left(engaged)
    }

    private suspend fun handedBack(kept: List<Engaged>, engaged: List<Engaged>) {
        val shown = kept.last()
        val result = router.returnTo(shown.entry)
        when (result.isSuccess) {
            true -> {
                chain.value = kept
                router.hold(holdOf(shown))
                left(engaged.drop(kept.size))
            }

            false -> {
                released(engaged)
            }
        }
        wakeUp()
    }

    private fun left(engaged: List<Engaged>) {
        engaged.asReversed().forEach { found -> environment.observer.conditionLeft(found.destination) }
    }

    private suspend fun entered(desired: RedirectCondition) {
        val last = attempt.value
        val isWaiting = last != null && last.condition === desired && last.settles == router.settles.value
        val target = environment.destinations.targetOf(desired.to)
        if (isWaiting || target == null) return
        if (chain.value.isEmpty()) {
            start.value = router.stack.value.page
                ?.id
        }
        val options = NavigationOptions(launch = desired.launch)
        val result = when (desired.isForced) {
            true -> router.forceTo(target = target, options = options)
            false -> router.navigateTo(target = target, options = options, kind = NavigationKind.Condition)
        }
        val entry = entryOf(result)
        attempt.value = Attempt(condition = desired, settles = router.settles.value).takeIf { entry == null }
        entry?.let { found -> engage(condition = desired, entry = found, destination = target.destination) }
    }

    private fun engage(condition: RedirectCondition, entry: Entry, destination: Destination<*, *>) {
        val engaged = Engaged(condition = condition, entry = entry.id, destination = destination, shown = entry)
        chain.update { found -> found + engaged }
        router.hold(holdOf(engaged))
        environment.observer.conditionEntered(destination)
    }

    private fun holdOf(engaged: Engaged): Set<Destination<*, *>>? {
        val condition = engaged.condition
        val allowed = condition.allowed + engaged.destination + engaged.shown.destination
        return allowed.takeIf { condition.isHolding }
    }

    private fun entryOf(result: NavigationResult): Entry? = when (result) {
        is NavigationResult.Navigated -> result.entry

        is NavigationResult.Redirected -> result.entry

        is NavigationResult.Denied, is NavigationResult.Blocked, NavigationResult.NotFound,
        is NavigationResult.TimedOut, is NavigationResult.Failed, NavigationResult.Busy, NavigationResult.NoHistory,
        NavigationResult.Cancelled,
        -> null
    }

    override fun toString(): String = "ConditionWatcher(conditions=${fixed.size}, engaged=${chain.value.size})"

    private class Engaged(
        val condition: RedirectCondition,
        val entry: EntryId,
        val destination: Destination<*, *>,
        val shown: Entry,
    )

    private class Attempt(val condition: RedirectCondition, val settles: Long)
}
