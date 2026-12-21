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

package com.davils.kiro.gallery.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.data.kanban.Kanban
import com.davils.kiro.ui.data.kanban.KanbanCard
import com.davils.kiro.ui.data.kanban.KanbanColumn
import com.davils.kiro.ui.data.kanban.kanbanStyle

private fun cards(prefix: String, vararg titles: String): List<KanbanCard> =
    titles.mapIndexed { index, title -> KanbanCard(id = "$prefix$index", title = title) }

private val chores: List<KanbanColumn> = listOf(
    KanbanColumn(
        id = "week",
        title = "This week",
        cards = cards("w", "Water the plants", "Pay the rent", "Call the bank"),
    ),
    KanbanColumn(id = "today", title = "Today", cards = cards("t", "Buy bread")),
    KanbanColumn(id = "later", title = "Later", cards = cards("l", "Paint the hallway", "Sort the photos")),
    KanbanColumn(id = "done", title = "Done", cards = emptyList()),
)

@Composable
internal fun KanbanCompactDemo() {
    var columns by remember { mutableStateOf(chores) }
    val theme = Theme.current
    val style = kanbanStyle().copy(
        columnWidth = 180.dp,
        cardPadding = theme.spacing(steps = 2f),
        cardGap = theme.spacing(steps = 1f),
        columnMinHeight = 96.dp,
    )
    Kanban(columns = columns, onMove = { move -> columns = move.applyTo(columns) }, style = style)
}
