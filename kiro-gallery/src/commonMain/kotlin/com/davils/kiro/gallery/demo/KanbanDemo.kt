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
import com.davils.kiro.ui.data.kanban.Kanban
import com.davils.kiro.ui.data.kanban.KanbanCard
import com.davils.kiro.ui.data.kanban.KanbanColumn

private val sprint: List<KanbanColumn> = listOf(
    KanbanColumn(
        id = "todo",
        title = "To do",
        cards = listOf(
            KanbanCard(id = "k1", title = "Sign up with an email link", description = "Accounts"),
            KanbanCard(id = "k2", title = "Export invoices as PDF", description = "Billing"),
            KanbanCard(id = "k3", title = "Keyboard help overlay"),
        ),
    ),
    KanbanColumn(
        id = "doing",
        title = "In progress",
        cards = listOf(
            KanbanCard(id = "k4", title = "Dark theme for charts", description = "Design system"),
            KanbanCard(id = "k5", title = "Retry failed uploads", description = "Storage"),
        ),
    ),
    KanbanColumn(
        id = "review",
        title = "In review",
        cards = listOf(KanbanCard(id = "k6", title = "Rate limit the public API", description = "Platform")),
    ),
    KanbanColumn(id = "done", title = "Done", cards = emptyList()),
)

@Composable
internal fun KanbanDemo() {
    var columns by remember { mutableStateOf(sprint) }
    Kanban(columns = columns, onMove = { move -> columns = move.applyTo(columns) })
}
