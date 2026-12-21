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
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel

private const val AMBER: Long = 0xCCF59E0B

private val palette: List<Color> = listOf(
    Color(color = 0xFFDC2626),
    Color(color = 0xFFF59E0B),
    Color(color = 0xFF16A34A),
    Color(color = 0xFF0F766E),
    Color(color = 0xFF2563EB),
    Color(color = 0xFF7C3AED),
    Color(color = 0xFF111827),
)

@Composable
internal fun ColorPickerSwatchesDemo() {
    var highlight by remember { mutableStateOf(Color(AMBER)) }
    Field {
        FieldLabel(text = "Highlight")
        ColorPicker(
            value = highlight,
            onValueChange = { picked -> highlight = picked },
            swatches = palette,
            isAlphaAllowed = true,
        )
        FieldDescription(text = "Marks the selected text; it may let the page show through.")
    }
}
