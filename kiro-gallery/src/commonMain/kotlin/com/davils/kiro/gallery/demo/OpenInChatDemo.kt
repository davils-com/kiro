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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.openinchat.OpenInChat
import com.davils.kiro.ui.ai.openinchat.OpenInChatTarget
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.BookOpen
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.LifeBuoy
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.content.transferContent
import kotlinx.coroutines.launch

private const val PROMPT: String = "Why did the deployment of billing-api fail at 02:14?"

@Composable
internal fun OpenInChatDemo() {
    var status by remember { mutableStateOf("Pick a chat for the prompt") }
    val clipboard = LocalTransferClipboard.current
    val scope = rememberCoroutineScope()
    val targets = listOf(
        OpenInChatTarget(label = "Team assistant", onOpen = { status = "Opened in Team assistant" }, icon = Lucide.Bot),
        OpenInChatTarget(label = "Support desk", onOpen = { status = "Sent to Support desk" }, icon = Lucide.LifeBuoy),
        OpenInChatTarget(label = "Runbooks", onOpen = { status = "Searched the runbooks" }, icon = Lucide.BookOpen),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(PROMPT)
        OpenInChat(
            prompt = PROMPT,
            targets = targets,
            onCopy = { prompt ->
                scope.launch {
                    val written = clipboard.write(transferContent { text(prompt) })
                    status = "Copied".takeIf { written.isSuccess } ?: "The clipboard refused the prompt"
                }
            },
        )
        Text(status)
    }
}
