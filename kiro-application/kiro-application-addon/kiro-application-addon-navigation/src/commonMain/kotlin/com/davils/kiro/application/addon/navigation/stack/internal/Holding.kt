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
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.PageHold
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class Holding(
    private val destinations: DestinationLookup,
    private val fixed: List<RedirectCondition> = emptyList(),
) {
    private val chain: MutableStateFlow<List<Engaged>> = MutableStateFlow(emptyList())
    private val failed: MutableStateFlow<Set<RedirectCondition>> = MutableStateFlow(emptySet())
    private val followed: MutableStateFlow<StateFlow<BackStack>?> = MutableStateFlow(null)
    private val shown: MutableStateFlow<PageHold?> = MutableStateFlow(null)

    val hold: StateFlow<PageHold?> = shown.asStateFlow()

    val engaged: List<Engaged> get() = chain.value

    private val candidates: List<RedirectCondition>
        get() {
            val page = followed.value?.run { value.page }
            val scoped = page?.run { destination.conditions }
            return fixed + engaged.map { found -> found.condition } + scoped.orEmpty()
        }

    val desired: RedirectCondition? get() = candidates.firstOrNull(::isActive)

    val current: PageHold?
        get() {
            val active = candidates.firstOrNull { condition -> condition.isHolding && isActive(condition) }
            val last = engaged.lastOrNull()?.run { condition }
            val ending = last?.takeIf { condition -> condition.isHolding }
            return (active ?: ending)?.let(::holdOf)
        }

    fun follow(stack: StateFlow<BackStack>) {
        followed.value = stack
        refresh()
    }

    fun refresh() {
        shown.update { current }
    }

    fun fail(condition: RedirectCondition) {
        failed.update { found -> found + condition }
    }

    fun isActive(condition: RedirectCondition): Boolean {
        val value = isolated { condition.condition.value }
        return condition !in failed.value && value.getOrDefault(false)
    }

    fun engage(engaged: Engaged) {
        chain.update { found -> found + engaged }
        refresh()
    }

    fun keep(kept: List<Engaged>) {
        chain.value = kept
        refresh()
    }

    fun isCovering(entries: List<Entry>): Boolean =
        engaged.any { found -> entries.any { entry -> entry === found.entry } }

    fun isHidden(entry: Entry): Boolean {
        val entries = followed.value?.run { value.entries }.orEmpty()
        val visible = current?.takeIf { hold -> hold.entry != null }?.shown(entries) ?: return false
        return visible.none { found -> found === entry || found.isAround(entry) }
    }

    override fun toString(): String = "Holding(engaged=${engaged.size})"

    private fun holdOf(condition: RedirectCondition): PageHold {
        val own = engaged.lastOrNull { found -> found.condition === condition }
        val target = destinations.destinationOf(condition.to)
        val entry = own?.run { entry }
        val named = condition.allowed + listOfNotNull(target, entry?.run { destination })
        val starts = named.flatMap { destination -> destination.sections }
        return PageHold(
            entry = entry?.run { id },
            destinations = named + starts.map { section -> section.destination },
            actions = condition.actions,
        )
    }

    private fun Entry.isAround(entry: Entry): Boolean {
        val nested = state.sections.value
            ?.entriesTopDown()
            .orEmpty()
        return nested.any { found -> found === entry }
    }
}
