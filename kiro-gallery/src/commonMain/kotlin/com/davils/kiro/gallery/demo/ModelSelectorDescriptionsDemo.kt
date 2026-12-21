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
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelector
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

private val described: List<ModelOption> = listOf(
    ModelOption(
        id = "atlas",
        label = "Atlas",
        group = "Hosted in the EU",
        description = "Careful answers for incident reviews",
        keywords = listOf("reasoning", "slow"),
    ),
    ModelOption(
        id = "breeze",
        label = "Breeze",
        group = "Hosted in the EU",
        description = "Quick answers for the chat",
        keywords = listOf("fast"),
    ),
    ModelOption(
        id = "local",
        label = "Workstation",
        group = "On this machine",
        description = "Stays offline, smaller context",
        keywords = listOf("private", "offline"),
    ),
)

@Composable
internal fun ModelSelectorDescriptionsDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<ModelOption?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Change the model") }
        Text("Model: ${chosen?.label ?: "none chosen"}")
    }
    ModelSelector(
        open = isOpen,
        onOpenChange = { open -> isOpen = open },
        models = described,
        selected = chosen?.id,
        onSelect = { model -> chosen = model },
    )
}
