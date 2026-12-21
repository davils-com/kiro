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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.transfer.content.TransferKey
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.content.transferKey
import com.davils.kiro.ui.transfer.drag.DropFilter
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kiro.ui.transfer.drag.dragSource
import com.davils.kiro.ui.transfer.drag.dropTarget
import com.davils.kiro.ui.transfer.drag.rememberDropTargetState

private val TaskKey: TransferKey<String> = transferKey("gallery.task")

@Composable
internal fun DragAndDropDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Tasks(title = "To do", tasks = listOf("Write the report", "Call the client"))
        Tasks(title = "Done", tasks = listOf("Book the room"))
    }
}

@Composable
private fun Tasks(title: String, tasks: List<String>) {
    var shown by remember { mutableStateOf(tasks) }
    val state = rememberDropTargetState()
    val target = Modifier.dropTarget(
        accepts = DropFilter(kinds = setOf(TransferKind.Text), keys = setOf(TaskKey)),
        state = state,
    ) { drop ->
        val task = drop.content[TaskKey] ?: drop.content.text.orEmpty()
        val isNew = task.isNotBlank() && task !in shown
        if (isNew) shown = shown + task
        isNew
    }
    val colors = Theme.current.colors
    val fill = colors.fill.hover.takeIf { state.isOver } ?: colors.surface.raised
    Card(modifier = Modifier.width(220.dp).heightIn(min = 180.dp).then(target)) {
        Column(
            modifier = Modifier.fillMaxWidth().background(fill),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, modifier = Modifier.padding(horizontal = 8.dp))
            shown.forEach { task -> Entry(task = task, onMoved = { shown = shown - task }) }
        }
    }
}

@Composable
private fun Entry(task: String, onMoved: () -> Unit) {
    val source = Modifier.dragSource(
        content = {
            transferContent {
                value(TaskKey, task)
                text(task)
            }
        },
        actions = setOf(TransferAction.Move, TransferAction.Copy),
        onFinish = { action -> if (action == TransferAction.Move) onMoved() },
    )
    val look = Modifier.fillMaxWidth().background(Theme.current.colors.fill.soft).padding(8.dp)
    Text(text = task, modifier = source.then(look))
}
