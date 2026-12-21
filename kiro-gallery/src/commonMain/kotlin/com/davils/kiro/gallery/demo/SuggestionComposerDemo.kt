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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.suggestion.Suggestion
import com.davils.kiro.ui.ai.suggestion.Suggestions
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Sparkles

private val starters = listOf("Write a status update", "Plan the migration", "List open risks")

@Composable
internal fun SuggestionComposerDemo() {
    var prompt by remember { mutableStateOf("") }
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Suggestions {
            starters.forEach { starter ->
                Suggestion(suggestion = starter, onClick = { text -> prompt = text }) {
                    Icon(icon = Lucide.Sparkles, placement = IconPlacement.Leading)
                    Text(starter)
                }
            }
        }
        Field {
            FieldLabel("Prompt")
            Textarea(value = prompt, onValueChange = { typed -> prompt = typed }, placeholder = "Ask anything")
        }
    }
}
