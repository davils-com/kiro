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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.route.internal.PercentCodec
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.EdgeRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelState
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PlaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.SplitRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull

internal class WorkspaceReader(lines: List<String>) {
    private val lines: List<List<String>> = lines.map { line -> line.split(SPACE) }
    private var position: Int = 0
    private var isBroken: Boolean = false

    fun read(): Outcome<WorkspaceRecord, SnapshotRefusal> {
        val record = WorkspaceRecord(
            views = all(WorkspaceText.VIEW, ::viewOf),
            homes = all(WorkspaceText.HOME, ::homeOf).toMap(),
            edges = all(WorkspaceText.SIZE, ::sizeOf).toMap(),
            panels = all(WorkspaceText.PANEL, ::panelOf),
            main = all(WorkspaceText.MAIN) { _ -> areas() }.flatten(),
            windows = all(WorkspaceText.WINDOW, ::windowOf),
        )
        val isWhole = !isBroken && position >= lines.size
        val refusal = WorkspaceRecords.snapshotOf(record).failureOrNull()
            ?: SnapshotRefusal.Malformed.takeUnless { isWhole }
        return refusal?.let { cause -> Outcome.Failure(cause) } ?: Outcome.Success(record)
    }

    override fun toString(): String = "WorkspaceReader(position=$position)"

    private fun <T : Any> all(word: String, read: (List<String>) -> T?): List<T> {
        val found = mutableListOf<T>()
        while (!isBroken && lines.getOrNull(position)?.first() == word) {
            val words = lines[position]
            position += 1
            val value = read(words.drop(1))
            value?.let { known -> found += known } ?: run { isBroken = true }
        }
        return found
    }

    private fun viewOf(words: List<String>): ViewRecord? {
        val id = words.first()
        val name = words.getOrNull(1)?.let { text -> PercentCodec.decode(text = text, isQuery = false).getOrNull() }
        val links = all(WorkspaceText.LINK) { link -> link.singleOrNull() }
        val isNamed = words.size == 1 || name != null
        return ViewRecord(id = id, name = name, links = links).takeIf { isNamed && words.size <= VIEW_WORDS }
    }

    private fun homeOf(words: List<String>): Pair<String, EdgeRecord>? {
        val edge = edgeOf(words.getOrNull(1))
        return edge?.takeIf { words.size == 2 }?.let { found -> words.first() to found }
    }

    private fun sizeOf(words: List<String>): Pair<EdgeRecord, Int>? {
        val edge = edgeOf(words.first())
        val share = words.getOrNull(1)?.let(::numberOf)
        if (edge == null || share == null || words.size != 2) return null
        return edge to share
    }

    private fun panelOf(words: List<String>): PanelRecord? {
        val edge = edgeOf(words.getOrNull(1))
        val state = PanelState.entries.firstOrNull { found -> nameOf(found) == words.getOrNull(2) }
        if (edge == null || state == null || words.size != PANEL_WORDS) return null
        return PanelRecord(view = words.first(), edge = edge, state = state)
    }

    private fun windowOf(words: List<String>): WindowRecord? {
        val place = placeOf(words)
        val isPlaced = words.isEmpty() || place != null
        return WindowRecord(place = place, areas = areas()).takeIf { isPlaced }
    }

    private fun placeOf(words: List<String>): PlaceRecord? {
        val numbers = words.take(NUMBERS).map(::numberOf)
        val [x, y] = listOf(numbers.getOrNull(0), numbers.getOrNull(1))
        val sizes = words.drop(2).zip(numbers.drop(2))
        val areSizes = sizes.all { [word, number] -> word == WorkspaceText.NONE || number != null }
        val mode = words.getOrNull(NUMBERS)
        val isKnown = mode == WorkspaceText.MAXIMIZED || mode == WorkspaceText.FLOATING
        val isWhole = areSizes && isKnown && words.size == PLACE_WORDS
        if (x == null || y == null || !isWhole) return null
        return PlaceRecord(
            x = x,
            y = y,
            width = numbers[2],
            height = numbers[NUMBERS - 1],
            isMaximized = mode == WorkspaceText.MAXIMIZED,
        )
    }

    private fun areas(): List<AreaRecord> {
        val found = mutableListOf<AreaRecord>()
        while (!isBroken && lines.getOrNull(position)?.first() in AREAS) {
            val words = lines[position]
            position += 1
            areaOf(words)?.let { area -> found += area } ?: run { isBroken = true }
        }
        return found
    }

    private fun areaOf(words: List<String>): AreaRecord? {
        val values = words.drop(1)
        return groupOf(values).takeIf { words.first() == WorkspaceText.GROUP } ?: splitOf(values)
    }

    private fun groupOf(words: List<String>): AreaRecord =
        AreaRecord(views = words.drop(1), active = words.firstOrNull())

    private fun splitOf(words: List<String>): AreaRecord? {
        val split = SplitRecord.entries.firstOrNull { found -> nameOf(found) == words.firstOrNull() }
        val shares = words.drop(1).map(::numberOf)
        if (split == null || shares.any { share -> share == null }) return null
        return AreaRecord(split = split, shares = shares.filterNotNull())
    }

    private fun edgeOf(word: String?): EdgeRecord? = EdgeRecord.entries.firstOrNull { edge -> nameOf(edge) == word }

    private fun nameOf(value: Enum<*>): String = value.name.lowercase()

    private fun numberOf(word: String): Int? = word.toIntOrNull()?.takeIf { number -> number.toString() == word }

    private companion object {
        const val SPACE: String = " "
        const val VIEW_WORDS: Int = 2
        const val PANEL_WORDS: Int = 3
        const val NUMBERS: Int = 4
        const val PLACE_WORDS: Int = 5
        val AREAS: List<String> = listOf(WorkspaceText.GROUP, WorkspaceText.SPLIT)
    }
}
