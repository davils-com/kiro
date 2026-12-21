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

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.chat.Chat
import com.davils.kiro.ui.ai.checkpoint.Checkpoint
import com.davils.kiro.ui.ai.promptinput.PromptInput
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptStatus
import com.davils.kiro.ui.ai.promptinput.rememberPromptInputState
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.bubble.Bubble
import com.davils.kiro.ui.components.bubble.BubbleContent
import com.davils.kiro.ui.components.message.Message
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

private const val THINK_MILLIS: Long = 1_200

private val opening: List<ChatTurn> = listOf(
    ChatTurn(isMine = true, text = "Which hosts failed the nightly backup?"),
    ChatTurn(isMine = false, text = "db-02 and files-01. Both ran out of space on the backup volume at 02:10."),
    ChatTurn(isMine = true, text = "How much space is left now?"),
    ChatTurn(isMine = false, text = "The volume has 38 GB free after the old snapshots were pruned at 06:00."),
)

@Composable
internal fun ChatDemo() {
    val turns = remember { mutableStateListOf<ChatTurn>().apply { addAll(opening) } }
    val state = rememberPromptInputState()
    var status by remember { mutableStateOf(PromptStatus.Ready) }
    LaunchedEffect(status) {
        if (status == PromptStatus.Submitted) {
            delay(THINK_MILLIS)
            turns += ChatTurn(isMine = false, text = "Noted. I will check the volume again after the next run.")
            status = PromptStatus.Ready
        }
    }
    Chat(
        modifier = Modifier.size(width = 640.dp, height = 520.dp),
        header = { Text("Backup report") },
        composer = {
            PromptInput(
                state = state,
                onSubmit = { text, _ ->
                    turns += ChatTurn(isMine = true, text = text)
                    state.clear()
                    status = PromptStatus.Submitted
                },
                status = status,
                handlers = PromptInputHandlers(onStop = { status = PromptStatus.Ready }),
            )
        },
    ) {
        turns.forEachIndexed { index, turn ->
            if (index == 2) {
                Checkpoint(
                    onRestore = { turns.removeRange(fromIndex = 2, toIndex = turns.size) },
                    label = "Before the follow-up",
                )
            }
            ChatTurnView(turn = turn)
        }
    }
}

@Composable
internal fun ChatTurnView(turn: ChatTurn) {
    val align = MessageAlign.End.takeIf { turn.isMine } ?: MessageAlign.Start
    val initials = "NJ".takeIf { turn.isMine } ?: "AI"
    Message(align = align, avatar = { Avatar { Text(initials) } }) {
        Bubble { BubbleContent { Text(turn.text) } }
    }
}
