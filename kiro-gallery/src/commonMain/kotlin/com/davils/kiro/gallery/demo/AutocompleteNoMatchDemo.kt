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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.autocomplete.AutocompleteOptions
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel

private val labels: List<String> = listOf("bug", "docs", "enhancement", "question", "security")

private val withHint: AutocompleteOptions = AutocompleteOptions(
    placeholder = "Label",
    emptyText = "No such label yet. Keep typing to create it.",
)

@Composable
internal fun AutocompleteNoMatchDemo() {
    var label by remember { mutableStateOf("") }
    Field(modifier = Modifier.width(280.dp)) {
        FieldLabel(text = "Label")
        Autocomplete(
            value = label,
            onValueChange = { typed -> label = typed },
            suggestions = labels,
            options = withHint,
        )
    }
}
