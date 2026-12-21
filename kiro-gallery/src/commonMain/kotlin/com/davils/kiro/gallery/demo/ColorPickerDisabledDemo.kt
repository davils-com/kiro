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
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel

private const val VIOLET: Long = 0xFF7C3AED

@Composable
internal fun ColorPickerDisabledDemo() {
    Field {
        FieldLabel(text = "Brand color")
        ColorPicker(value = Color(VIOLET), onValueChange = {}, enabled = false)
        FieldDescription(text = "Managed by the organization.")
    }
}
