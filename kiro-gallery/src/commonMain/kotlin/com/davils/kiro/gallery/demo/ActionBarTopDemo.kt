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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.FolderInput
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Tag

private val files: List<String> = listOf("Contract.pdf", "Offer-2026-12.pdf", "Minutes-2026-12-18.md")

@Composable
internal fun ActionBarTopDemo() {
    var selected by remember { mutableStateOf(setOf("Contract.pdf")) }
    Column(modifier = Modifier.widthIn(min = 420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.heightIn(min = 56.dp), contentAlignment = Alignment.CenterStart) {
            ActionBar(open = selected.isNotEmpty(), onClose = { selected = emptySet() }, side = Side.Top) {
                selection(count = selected.size)
                separator()
                action {
                    Button(onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                        Icon(icon = Lucide.FolderInput, placement = IconPlacement.Leading)
                        Text("Move")
                    }
                }
                action(enabled = false) {
                    Button(onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm, enabled = false) {
                        Icon(icon = Lucide.Tag, placement = IconPlacement.Leading)
                        Text("Label")
                    }
                }
                close()
            }
        }
        files.forEach { file ->
            LabelledControl(label = file) {
                Checkbox(
                    checked = file in selected,
                    onCheckedChange = { isOn -> selected = (selected + file).takeIf { isOn } ?: selected - file },
                )
            }
        }
    }
}
