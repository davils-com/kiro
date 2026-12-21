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
import com.davils.kiro.ui.components.togglegroup.ToggleGroup
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Italic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Strikethrough
import com.davils.kiro.ui.icons.lucide.Underline

@Composable
internal fun ToggleGroupMultipleDemo() {
    var formats by remember { mutableStateOf(setOf("italic")) }
    ToggleGroup(selected = formats, onSelectedChange = { chosen -> formats = chosen }, isMultiple = true) {
        item(value = "italic") { Icon(icon = Lucide.Italic, contentDescription = "Italic") }
        item(value = "underline") { Icon(icon = Lucide.Underline, contentDescription = "Underline") }
        item(value = "strikethrough") { Icon(icon = Lucide.Strikethrough, contentDescription = "Strikethrough") }
    }
}
