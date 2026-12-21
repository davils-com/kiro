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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.promptinput.PromptAttachment
import com.davils.kiro.ui.ai.promptinput.PromptInput
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptInputState
import com.davils.kiro.ui.components.attachment.AttachmentState
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UPLOAD_MILLIS: Long = 1_500

@Composable
internal fun PromptInputAttachmentsDemo() {
    val scope = rememberCoroutineScope()
    var files by remember { mutableIntStateOf(1) }
    val state = remember {
        PromptInputState(
            text = "Summarise the findings of the audit",
            attachments = listOf(
                PromptAttachment(id = "audit", name = "audit.pdf", description = "1.2 MB", icon = Lucide.FileText),
            ),
        )
    }
    PromptInput(
        state = state,
        onSubmit = { _, _ -> state.clear() },
        modifier = Modifier.width(560.dp),
        handlers = PromptInputHandlers(
            onAttach = {
                files += 1
                val file = PromptAttachment(id = "notes-$files", name = "notes-$files.txt", icon = Lucide.FileText)
                state.attach(file.copy(state = AttachmentState.Uploading, description = "Uploading"))
                scope.launch {
                    delay(UPLOAD_MILLIS)
                    state.attach(file.copy(description = "4 KB"))
                }
            },
        ),
    )
}
