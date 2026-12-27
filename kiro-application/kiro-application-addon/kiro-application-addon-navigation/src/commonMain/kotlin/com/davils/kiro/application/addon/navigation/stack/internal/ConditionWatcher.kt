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

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.stack.BackStack
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class ConditionWatcher(
    private val router: PageRouterImpl,
    private val environment: RouterEnvironment,
    private val fixed: List<RedirectCondition>,
) {
    private val holding: Holding get() = environment.holding
    private val watched: MutableStateFlow<Set<RedirectCondition>> = MutableStateFlow(emptySet())
    private val attempt: MutableStateFlow<Attempt?> = MutableStateFlow(null)
    private val wake: Channel<Unit> = Channel(Channel.CONFLATED)

    val base: Engaged? get() = holding.engaged.firstOrNull()

    fun watch() {
        fixed.forEach(::watch)
    }

    suspend fun settle() {
        router.stack.value.page
            ?.run { destination.conditions.forEach(::watch) }
        reconcile()
    }

    fun start() {
        val scope = environment.scope
        scope.launch { wake.receiveAsFlow().collect { _ -> reconcile() } }
        scope.launch { router.stack.collect(::followed) }
        scope.launch { router.settles.collect { _ -> wakeUp() } }
    }

    private fun followed(stack: BackStack) {
        stack.page?.run { destination.conditions.forEach(::watch) }
        holding.refresh()
        wakeUp()
    }

    private fun watch(condition: RedirectCondition) {
        val before = watched.getAndUpdate { found -> found + condition }
        if (condition in before) return
        val flow: Flow<Boolean> = condition.condition
        val contained = flow.catch { cause ->
            environment.observer.conditionFailed(cause)
            holding.fail(condition)
            emit(false)
        }
        environment.scope.launch(start = CoroutineStart.UNDISPATCHED) {
            contained.collect { value -> changed(condition = condition, value = value) }
        }
    }

    private fun changed(condition: RedirectCondition, value: Boolean) {
        holding.refresh()
        if (value && condition.isHolding) router.interrupt()
        wakeUp()
    }

    private fun wakeUp() {
        val _ = wake.trySend(Unit)
    }

    private suspend fun reconcile() {
        dropLost()
        val desired = holding.desired
        val engaged = holding.engaged
        val kept = engaged.dropLastWhile { found ->
            found.condition !== desired && !holding.isActive(found.condition)
        }
        val isShown = desired === kept.lastOrNull()?.condition
        if (desired == null) attempt.value = null
        when {
            kept.size < engaged.size -> ended(active = kept, engaged = engaged)
            desired != null && !isShown -> entered(desired)
        }
    }

    private fun dropLost() {
        val engaged = holding.engaged
        val kept = engaged.dropLastWhile(::isLost)
        if (kept.size == engaged.size) return
        holding.keep(kept)
        left(engaged.drop(kept.size))
    }

    private fun isLost(engaged: Engaged): Boolean {
        val stack = router.stack.value
        val page = stack.page
        val isGone = stack.entries.none { entry -> entry === engaged.entry }
        val isOutside = holding.current?.let { hold -> page == null || !hold.allows(page.destination) } == true
        return isGone && isOutside
    }

    private suspend fun ended(active: List<Engaged>, engaged: List<Engaged>) {
        val entries = router.stack.value.entries
        val kept = active.dropLastWhile { found -> entries.none { entry -> entry === found.entry } }
        val lower = kept.lastOrNull()
        val isReturning = lower != null || engaged.last().condition.isReturning
        val over = engaged.drop(kept.size)
        val comeback = Comeback(
            covered = over.first().covered,
            anchor = lower?.run { entry.id } ?: over.first().origin,
            covers = over.map { found -> found.entry.id }.toSet(),
        )
        val isEnded = !isReturning || router.comeBack(comeback)
        if (isEnded) finished(kept = kept, engaged = engaged)
    }

    private fun finished(kept: List<Engaged>, engaged: List<Engaged>) {
        holding.keep(kept)
        left(engaged.drop(kept.size))
        wakeUp()
    }

    private fun left(engaged: List<Engaged>) {
        engaged.asReversed().forEach { found ->
            targetOf(found.condition)?.run { environment.observer.conditionLeft(destination) }
        }
    }

    private fun targetOf(condition: RedirectCondition): Target? = environment.destinations.targetOf(condition.to)

    private suspend fun entered(desired: RedirectCondition) {
        val last = attempt.value
        val settles = router.settles.value
        val isWaiting = last != null && last.condition === desired && last.settles == settles
        val target = targetOf(desired)
        if (isWaiting || target == null) return
        val result = router.enter(target = target, condition = desired)
        attempt.value = Attempt(condition = desired, settles = settles).takeUnless { result.isSuccess }
        if (result.isSuccess) environment.observer.conditionEntered(target.destination)
    }

    override fun toString(): String = "ConditionWatcher(conditions=${fixed.size}, engaged=${holding.engaged.size})"

    private class Attempt(val condition: RedirectCondition, val settles: Long)
}
