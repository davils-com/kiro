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

package com.davils.kiro.ui.data.fixture

import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.data.gantt.GanttFeature
import com.davils.kiro.ui.data.gantt.GanttMarker
import com.davils.kiro.ui.data.gantt.GanttStyles
import com.davils.kiro.ui.data.kanban.KanbanCard
import com.davils.kiro.ui.data.kanban.KanbanColumn
import com.davils.kiro.ui.data.kanban.KanbanMove
import com.davils.kiro.ui.data.kanban.KanbanStyles
import kotlinx.datetime.LocalDate

private val day: LocalDate = LocalDate.fromEpochDays(0)

internal fun boardSamples(): List<ValueSample> = kanbanSamples() + ganttSamples()

private fun ganttSamples(): List<ValueSample> {
    val gantt = GanttStyles.Default.resolve(Theme.light())
    val feature = GanttFeature(id = "f", name = "Design", start = day, end = day, group = "Web")
    val marker = GanttMarker(id = "m", label = "Beta", date = day)
    return listOf(
        ValueSample(name = "GanttStyle", value = gantt, copy = gantt.copy(), changed = gantt.copy(todayLabel = "")),
        ValueSample(name = "GanttFeature", value = feature, copy = feature.copy(), changed = feature.copy(group = "")),
        ValueSample(name = "GanttMarker", value = marker, copy = marker.copy(), changed = marker.copy(label = "")),
    )
}

private fun kanbanSamples(): List<ValueSample> {
    val kanban = KanbanStyles.Default.resolve(Theme.light())
    val card = KanbanCard(id = "a", title = "Plan", description = "Pick a date")
    val column = KanbanColumn(id = "todo", title = "To do", cards = listOf(card))
    val move = KanbanMove(cardId = "a", fromColumn = "todo", toColumn = "done", toIndex = 0)
    return listOf(
        ValueSample(name = "KanbanStyle", value = kanban, copy = kanban.copy(), changed = kanban.copy(emptyText = "")),
        ValueSample(name = "KanbanCard", value = card, copy = card.copy(), changed = card.copy(description = "")),
        ValueSample(
            name = "KanbanColumn",
            value = column,
            copy = column.copy(),
            changed = column.copy(cards = emptyList()),
        ),
        ValueSample(name = "KanbanMove", value = move, copy = move.copy(), changed = move.copy(toIndex = 1)),
    )
}
