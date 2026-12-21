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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.chat.Chat
import com.davils.kiro.ui.ai.promptinput.PromptInput
import com.davils.kiro.ui.ai.promptinput.rememberPromptInputState
import com.davils.kiro.ui.ai.suggestion.Suggestion
import com.davils.kiro.ui.ai.suggestion.Suggestions

private val starters: List<String> = listOf(
    "Summarise last night's alerts",
    "Which certificates expire this month?",
    "Draft a change request",
)

@Composable
internal fun ChatEmptyDemo() {
    val turns = remember { mutableStateListOf<ChatTurn>() }
    val state = rememberPromptInputState()
    Chat(
        modifier = Modifier.size(width = 640.dp, height = 420.dp),
        isEmpty = turns.isEmpty(),
        composer = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (turns.isEmpty()) {
                    Suggestions {
                        starters.forEach { starter -> Suggestion(suggestion = starter, onClick = { state.text = it }) }
                    }
                }
                PromptInput(
                    state = state,
                    onSubmit = { text, _ ->
                        turns += ChatTurn(isMine = true, text = text)
                        state.clear()
                    },
                )
            }
        },
    ) {
        turns.forEach { turn -> ChatTurnView(turn = turn) }
    }
}
