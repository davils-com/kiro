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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.speechinput.SpeechInput
import com.davils.kiro.ui.ai.speechinput.SpeechInputState
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

@Composable
internal fun SpeechInputDemo() {
    var state by remember { mutableStateOf(SpeechInputState.Idle) }
    var heard by remember { mutableStateOf("Press the microphone and say something.") }
    LaunchedEffect(state) {
        if (state == SpeechInputState.Processing) {
            delay(timeMillis = 1_200)
            heard = "Book a table for four on Friday at seven."
            state = SpeechInputState.Idle
        }
    }
    Row(
        modifier = Modifier.padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpeechInput(
            state = state,
            onToggle = {
                state = SpeechInputState.Listening.takeIf { state == SpeechInputState.Idle }
                    ?: SpeechInputState.Processing
            },
        )
        Text(heard)
    }
}
