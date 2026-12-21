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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.queue.Queue
import com.davils.kiro.ui.ai.queue.QueueItem
import com.davils.kiro.ui.ai.queue.QueueItemAction
import com.davils.kiro.ui.ai.queue.QueueItemState
import com.davils.kiro.ui.ai.queue.QueueSection
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Send
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun QueueDemo() {
    val queued = remember { mutableStateListOf("Also check the proxy certificates", "Then open a ticket") }
    Queue(modifier = Modifier.width(480.dp)) {
        QueueSection(title = "Queued messages", count = queued.size) {
            queued.forEach { message ->
                QueueItem(text = message) {
                    QueueItemAction(onClick = { queued.remove(message) }, icon = Lucide.Send, label = "Send now")
                    QueueItemAction(onClick = { queued.remove(message) }, icon = Lucide.Trash, label = "Remove")
                }
            }
        }
        QueueSection(title = "Todo", count = 3) {
            QueueItem(text = "Read the scan report", state = QueueItemState.Done)
            QueueItem(text = "Compare the open ports with the baseline", state = QueueItemState.Active)
            QueueItem(text = "Write the summary")
        }
    }
}
