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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.subagent.Subagent
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

private const val TICK_MILLIS: Long = 900L
private val helpers: List<Pair<String, String>> = listOf(
    "Frontend" to "Move the settings page to the new tokens",
    "Backend" to "Add the appearance field to the profile API",
    "Reviewer" to "Check both changes against the contrast rules",
)

@Composable
internal fun SubagentParallelDemo() {
    var finished by remember { mutableIntStateOf(helpers.size) }
    var runs by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf("") }
    LaunchedEffect(runs) {
        if (runs > 0) {
            finished = 0
            while (finished < helpers.size) {
                delay(TICK_MILLIS)
                finished += 1
            }
        }
    }
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { runs += 1 }, variant = ButtonVariant.Outline, enabled = finished == helpers.size) {
            Text("Run again")
        }
        helpers.forEachIndexed { index, (name, task) ->
            Subagent(
                name = name,
                task = task,
                state = RunState.Completed.takeIf { index < finished } ?: RunState.Running,
                expanded = open == name,
                onExpandedChange = { isOpen -> open = name.takeIf { isOpen }.orEmpty() },
            ) {
                Text("Working on: $task")
            }
        }
    }
}
