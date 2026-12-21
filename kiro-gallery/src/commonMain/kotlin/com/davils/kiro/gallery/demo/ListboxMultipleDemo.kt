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
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.listbox.Listbox
import com.davils.kiro.ui.components.text.Text

private val weekdays: List<String> = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")

@Composable
internal fun ListboxMultipleDemo() {
    var days by remember { mutableStateOf(setOf("Monday", "Thursday")) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Field {
            FieldLabel(text = "Send the digest on")
            Listbox(
                selected = days,
                onSelectedChange = { chosen -> days = chosen },
                modifier = Modifier.width(240.dp),
                isMultiple = true,
            ) {
                weekdays.forEach { day -> option(value = day, label = day) }
            }
        }
        Text("${days.size} of ${weekdays.size} days")
    }
}
