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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.timer.Timer
import com.davils.kiro.ui.components.timer.TimerUnit
import com.davils.kiro.ui.components.timer.rememberTimerState
import kotlin.time.Duration

@Composable
internal fun TimerStopwatchDemo() {
    val state = rememberTimerState()
    var lap by remember { mutableStateOf<Duration?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Timer(state = state, units = listOf(TimerUnit.Minutes, TimerUnit.Seconds, TimerUnit.Milliseconds))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = state::resume, enabled = !state.isRunning) { Text("Start") }
            Button(onClick = state::pause, variant = ButtonVariant.Outline, enabled = state.isRunning) {
                Text("Stop")
            }
            Button(onClick = { lap = state.elapsed }, variant = ButtonVariant.Outline) { Text("Lap") }
            Button(
                onClick = {
                    state.reset()
                    lap = null
                },
                variant = ButtonVariant.Ghost,
            ) { Text("Reset") }
        }
        Text(text = lap?.let { time -> "Last lap at $time" } ?: "No lap yet", color = theme.colors.content.subtle)
    }
}
