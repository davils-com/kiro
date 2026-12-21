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
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.input.Textarea

@Composable
internal fun TextareaStatesDemo() {
    var reason by remember { mutableStateOf("") }
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Field(isInvalid = reason.isBlank()) {
            FieldLabel(text = "Invalid while empty")
            Textarea(value = reason, onValueChange = { typed -> reason = typed }, isInvalid = reason.isBlank())
        }
        Field {
            FieldLabel(text = "Read only")
            Textarea(
                value = "Deployed by the release pipeline on every tag.",
                onValueChange = {},
                options = InputOptions(isReadOnly = true),
            )
        }
        Field {
            FieldLabel(text = "Disabled")
            Textarea(value = "Comments are closed for this issue.", onValueChange = {}, enabled = false)
        }
    }
}
