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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.data.kanban.Kanban
import com.davils.kiro.ui.data.kanban.KanbanCard
import com.davils.kiro.ui.data.kanban.KanbanCardText
import com.davils.kiro.ui.data.kanban.KanbanColumn

private const val HIGH: String = "High"
private const val LOW: String = "Low"

private val tickets: Map<String, Pair<String, String>> = mapOf(
    "t1" to (HIGH to "AL"),
    "t2" to (LOW to "GH"),
    "t3" to (HIGH to "KJ"),
    "t4" to (LOW to "AL"),
)

private val support: List<KanbanColumn> = listOf(
    KanbanColumn(
        id = "new",
        title = "New",
        cards = listOf(
            KanbanCard(id = "t1", title = "Cannot reset password", description = "#4821"),
            KanbanCard(id = "t2", title = "Typo on the pricing page", description = "#4825"),
        ),
    ),
    KanbanColumn(
        id = "open",
        title = "Open",
        cards = listOf(KanbanCard(id = "t3", title = "Invoice shows the wrong tax", description = "#4790")),
    ),
    KanbanColumn(
        id = "solved",
        title = "Solved",
        cards = listOf(KanbanCard(id = "t4", title = "Add a second admin", description = "#4702")),
    ),
)

@Composable
internal fun KanbanCardsDemo() {
    var columns by remember { mutableStateOf(support) }
    var opened by remember { mutableStateOf("Click a ticket or press Enter on it to open it.") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Kanban(
            columns = columns,
            onMove = { move -> columns = move.applyTo(columns) },
            onOpen = { card -> opened = "Opened ${card.description}: ${card.title}" },
        ) { card ->
            val (priority, owner) = tickets.getValue(card.id)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                KanbanCardText(card = card, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val variant = BadgeVariant.Default.takeIf { priority == HIGH } ?: BadgeVariant.Secondary
                    Badge(variant = variant) { Text(priority) }
                    Avatar(size = AvatarSize.Sm) { Text(owner) }
                }
            }
        }
        Text(text = opened, color = Theme.current.colors.content.subtle)
    }
}
