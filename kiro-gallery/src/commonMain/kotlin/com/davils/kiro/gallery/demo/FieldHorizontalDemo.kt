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
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.nativeselect.NativeSelect

@Composable
internal fun FieldHorizontalDemo() {
    var name by remember { mutableStateOf("Ada Lovelace") }
    var language by remember { mutableStateOf("en") }
    FieldGroup(modifier = Modifier.width(420.dp)) {
        Field(orientation = FieldOrientation.Horizontal) {
            FieldLabel(text = "Display name")
            Input(value = name, onValueChange = { typed -> name = typed }, modifier = Modifier.width(240.dp))
        }
        Field(orientation = FieldOrientation.Horizontal) {
            FieldLabel(text = "Language")
            NativeSelect(selected = language, onSelectedChange = { chosen -> language = chosen }) {
                option(value = "en", label = "English")
                option(value = "de", label = "German")
            }
        }
    }
}
