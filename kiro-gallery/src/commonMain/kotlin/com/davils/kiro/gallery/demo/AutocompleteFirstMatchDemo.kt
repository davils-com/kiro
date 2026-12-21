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
import com.davils.kiro.ui.components.autocomplete.AutocompleteFilter
import com.davils.kiro.ui.components.autocomplete.AutocompleteOptions
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel

private val branches: List<String> = listOf("develop", "main", "release/3.0", "release/2.5", "feature/gallery")

private val fromTheStart: AutocompleteOptions = AutocompleteOptions(
    placeholder = "Branch name",
    filter = AutocompleteFilter.StartsWith,
    isFirstHighlighted = true,
    isClearable = true,
)

@Composable
internal fun AutocompleteFirstMatchDemo() {
    var branch by remember { mutableStateOf("re") }
    Field(modifier = Modifier.width(280.dp)) {
        FieldLabel(text = "Base branch")
        Autocomplete(
            value = branch,
            onValueChange = { typed -> branch = typed },
            suggestions = branches,
            options = fromTheStart,
        )
        FieldDescription(text = "Enter takes the first branch that starts with what you typed.")
    }
}
