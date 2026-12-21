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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelector
import com.davils.kiro.ui.ai.modelselector.ModelSelectorTrigger
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Brain
import com.davils.kiro.ui.icons.lucide.Feather
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Zap

private val models: List<ModelOption> = listOf(
    ModelOption(id = "atlas", label = "Atlas", group = "Large"),
    ModelOption(id = "cobalt", label = "Cobalt", group = "Large"),
    ModelOption(id = "breeze", label = "Breeze", group = "Fast"),
    ModelOption(id = "spark", label = "Spark", group = "Fast"),
    ModelOption(id = "quill", label = "Quill", group = "Writing"),
)

private val groupIcons: Map<String, IconGraphic> = mapOf("Fast" to Lucide.Zap, "Writing" to Lucide.Feather)

@Composable
internal fun ModelSelectorDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf(models.first()) }
    ModelSelectorTrigger(onClick = { isOpen = true }, selected = chosen)
    ModelSelector(
        open = isOpen,
        onOpenChange = { open -> isOpen = open },
        models = models,
        selected = chosen.id,
        onSelect = { model -> chosen = model },
    ) { model ->
        Icon(icon = groupIcons[model.group] ?: Lucide.Brain, contentDescription = null)
    }
}
