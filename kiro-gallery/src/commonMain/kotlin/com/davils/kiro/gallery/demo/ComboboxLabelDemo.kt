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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.combobox.comboboxStyle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.select.SelectSize

private val members: List<String> = listOf("Ada Lovelace", "Alan Turing", "Grace Hopper", "Linus Torvalds")

@Composable
internal fun ComboboxLabelDemo() {
    var assignee by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Field(modifier = Modifier.width(280.dp)) {
            FieldLabel(text = "Assignee")
            Combobox(
                items = members,
                selected = assignee,
                onSelectedChange = { chosen -> assignee = chosen },
                label = { name -> name },
                modifier = Modifier.fillMaxWidth(),
                options = ComboboxOptions(placeholder = "Select a member"),
            )
            FieldDescription(text = "The assignee is notified by email.")
        }
        Field(modifier = Modifier.width(280.dp)) {
            FieldLabel(text = "Reviewer")
            Combobox(
                items = members,
                selected = members.first(),
                onSelectedChange = {},
                label = { name -> name },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                style = comboboxStyle(SelectSize.Sm),
            )
        }
    }
}
