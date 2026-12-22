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
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.text.Text

private val countries: Map<String, String> = mapOf(
    "AT" to "Austria",
    "CH" to "Switzerland",
    "DE" to "Germany",
    "FR" to "France",
    "IT" to "Italy",
    "NL" to "Netherlands",
)

@Composable
internal fun ComboboxValuesDemo() {
    var code by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Combobox(
            items = countries.keys.toList(),
            selected = code,
            onSelectedChange = { chosen -> code = chosen },
            label = { key -> countries.getValue(key) },
            modifier = Modifier.width(240.dp),
            options = ComboboxOptions(placeholder = "Select a country", emptyText = "No country with that name."),
        )
        Text("Country code: ${code ?: "none"}", color = theme.colors.content.subtle)
    }
}
