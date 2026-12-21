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
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.timer.Timer
import com.davils.kiro.ui.components.timer.TimerUnit
import com.davils.kiro.ui.components.timer.rememberTimerState
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun TimerDemo() {
    val state = rememberTimerState(duration = 25.minutes)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Timer(state = state, units = listOf(TimerUnit.Minutes, TimerUnit.Seconds))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = state::resume, enabled = !state.isRunning && !state.isComplete) { Text("Start") }
            Button(onClick = state::pause, variant = ButtonVariant.Outline, enabled = state.isRunning) {
                Text("Pause")
            }
            Button(onClick = state::reset, variant = ButtonVariant.Ghost) { Text("Reset") }
        }
    }
}
