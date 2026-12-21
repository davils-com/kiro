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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.popover.PopoverDescription
import com.davils.kiro.ui.components.popover.PopoverHeader
import com.davils.kiro.ui.components.popover.PopoverTitle
import com.davils.kiro.ui.components.text.Text

private const val BLUE: Long = 0xFF2563EB

@Composable
internal fun ColorPickerPopoverDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(Color(BLUE)) }
    var label by remember { mutableStateOf(Color(BLUE)) }
    Popover(
        expanded = isOpen,
        onExpandedChange = { open -> isOpen = open },
        trigger = {
            Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) {
                Box(modifier = Modifier.size(14.dp).background(color = saved, shape = CircleShape))
                Text("Label color")
            }
        },
    ) {
        PopoverHeader {
            PopoverTitle(text = "Label color")
            PopoverDescription(text = "Shown beside the name of the project.")
        }
        ColorPicker(
            value = label,
            onValueChange = { picked -> label = picked },
            onValueCommit = { settled -> saved = settled },
        )
    }
}
