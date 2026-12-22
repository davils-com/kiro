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
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.components.sheet.SheetBody
import com.davils.kiro.ui.components.sheet.SheetDescription
import com.davils.kiro.ui.components.sheet.SheetHeader
import com.davils.kiro.ui.components.sheet.SheetTitle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SheetSizeDemo() {
    var isOpen by remember { mutableStateOf(false) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Open wide sheet") }
    Sheet(open = isOpen, onOpenChange = { open -> isOpen = open }, size = 560.dp) {
        SheetHeader {
            SheetTitle(text = "Release notes")
            SheetDescription(text = "This sheet is 560 dp wide, or as wide as the window.")
        }
        SheetBody { Text("The network map now loads twice as fast and remembers its zoom.") }
    }
}
