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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelector
import com.davils.kiro.ui.ai.modelselector.ModelSelectorTrigger
import com.davils.kiro.ui.ai.promptinput.PromptInput
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptStatus
import com.davils.kiro.ui.ai.promptinput.rememberPromptInputState
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

private const val WAIT_MILLIS: Long = 800
private const val ANSWER_MILLIS: Long = 2_000

private val composerModels: List<ModelOption> = listOf(
    ModelOption(id = "atlas", label = "Atlas", group = "Large"),
    ModelOption(id = "breeze", label = "Breeze", group = "Fast"),
)

@Composable
internal fun PromptInputDemo() {
    val state = rememberPromptInputState()
    val sent = remember { mutableStateListOf<String>() }
    var status by remember { mutableStateOf(PromptStatus.Ready) }
    var model by remember { mutableStateOf(composerModels.first()) }
    var isPicking by remember { mutableStateOf(false) }
    LaunchedEffect(status) {
        if (status == PromptStatus.Submitted) {
            delay(WAIT_MILLIS)
            status = PromptStatus.Streaming
        }
        if (status == PromptStatus.Streaming) {
            delay(ANSWER_MILLIS)
            status = PromptStatus.Ready
        }
    }
    Column(modifier = Modifier.width(560.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        sent.forEach { message -> Text("You: $message") }
        PromptInput(
            state = state,
            onSubmit = { text, _ ->
                sent += text
                state.clear()
                status = PromptStatus.Submitted
            },
            status = status,
            handlers = PromptInputHandlers(onStop = { status = PromptStatus.Ready }),
        ) {
            ModelSelectorTrigger(onClick = { isPicking = true }, selected = model)
        }
    }
    ModelSelector(
        open = isPicking,
        onOpenChange = { open -> isPicking = open },
        models = composerModels,
        selected = model.id,
        onSelect = { option -> model = option },
    )
}
