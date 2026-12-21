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
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Download
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Share2

private val photos: List<String> = listOf("Harbour at dawn", "Rooftops in the rain", "Market hall", "Night train")

@Composable
internal fun ActionBarCustomDemo() {
    var selected by remember { mutableStateOf(setOf("Market hall")) }
    Column(
        modifier = Modifier.widthIn(min = 460.dp).heightIn(min = 260.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            photos.forEach { photo ->
                LabelledControl(label = photo) {
                    Checkbox(
                        checked = photo in selected,
                        onCheckedChange = { isOn -> selected = (selected + photo).takeIf { isOn } ?: selected - photo },
                    )
                }
            }
        }
        ActionBar(
            open = selected.isNotEmpty(),
            onClose = { selected = emptySet() },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            selection(count = selected.size)
            content { Text("of ${photos.size} photos", color = theme.colors.content.subtle) }
            separator()
            action {
                Button(onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                    Icon(icon = Lucide.Share2, placement = IconPlacement.Leading)
                    Text("Share")
                }
            }
            action {
                Button(onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                    Icon(icon = Lucide.Download, placement = IconPlacement.Leading)
                    Text("Download")
                }
            }
            close { onClose -> Button(onClick = onClose, size = ButtonSize.Sm) { Text("Done") } }
        }
    }
}
