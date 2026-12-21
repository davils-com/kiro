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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.steps.Steps
import com.davils.kiro.ui.components.text.Text

private val pages: List<Pair<String, String>> = listOf(
    "Workspace" to "Name the workspace and pick its address.",
    "Members" to "Invite the people you work with.",
    "Plan" to "Choose what the workspace may use.",
)

@Composable
internal fun StepsButtonsDemo() {
    var current by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.width(560.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Steps(current = current, onCurrentChange = { chosen -> current = chosen }, isLinear = true) {
            pages.forEach { [title, text] -> step(title = title) { Text(text) } }
        }
        if (current == pages.size) Text("The workspace is ready.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { current -= 1 }, variant = ButtonVariant.Outline, enabled = current > 0) { Text("Back") }
            Button(onClick = { current += 1 }, enabled = current < pages.size) {
                Text("Finish".takeIf { current == pages.lastIndex } ?: "Next")
            }
        }
    }
}
