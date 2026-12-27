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

package com.davils.kiro.application.addon.navigation.outlet.internal

import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.runningFold

internal class OverlayFrame private constructor(val shown: List<Entry>, private val open: Set<EntryId>) {
    fun isOpen(entry: Entry): Boolean = entry.id in open

    fun next(overlays: List<Entry>, released: Set<EntryId>): OverlayFrame {
        val ids = overlays.map { entry -> entry.id }.toSet()
        val leaving = shown.filterNot { entry -> entry.id in ids || entry.id in released }
        val next = leaving.fold(overlays) { entries, entry -> entries.withLeaving(entry) }
        return OverlayFrame(shown = next, open = ids)
    }

    override fun toString(): String = "OverlayFrame(open=${open.size}, leaving=${shown.size - open.size})"

    private fun List<Entry>.withLeaving(entry: Entry): List<Entry> {
        val before = shown.takeWhile { other -> other !== entry }
        val below = before.lastOrNull { other -> other in this }
        val position = below?.let { found -> indexOf(found) + 1 } ?: 0
        return take(position) + entry + drop(position)
    }

    companion object {
        private val EMPTY: OverlayFrame = OverlayFrame(shown = emptyList(), open = emptySet())

        fun of(pages: PageRouter): OverlayFrame =
            EMPTY.next(overlays = pages.stack.value.overlays, released = emptySet())

        fun follow(pages: PageRouter, released: Flow<Set<EntryId>>): Flow<OverlayFrame> {
            val changes = combine(pages.stack, released) { stack, gone -> stack.overlays to gone }
            val frames = changes.runningFold(EMPTY) { frame, [overlays, gone] ->
                frame.next(overlays = overlays, released = gone)
            }
            return frames.drop(1)
        }
    }
}
