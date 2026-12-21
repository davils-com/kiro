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
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Archive
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Trash

private val mails: List<String> = listOf(
    "Quarterly report is ready",
    "Invoice 2026-118 from Hetzner",
    "Offsite in March: please vote",
    "Release notes for Kore 3.4.1",
)

@Composable
internal fun ActionBarDemo() {
    var selected by remember { mutableStateOf(mails.take(n = 2).toSet()) }
    Column(
        modifier = Modifier.widthIn(min = 420.dp).heightIn(min = 260.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            mails.forEach { mail ->
                LabelledControl(label = mail) {
                    Checkbox(
                        checked = mail in selected,
                        onCheckedChange = { isOn -> selected = (selected + mail).takeIf { isOn } ?: selected - mail },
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
            separator()
            action {
                Button(onClick = { selected = emptySet() }, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                    Icon(icon = Lucide.Archive, placement = IconPlacement.Leading)
                    Text("Archive")
                }
            }
            action {
                Button(onClick = { selected = emptySet() }, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                    Icon(icon = Lucide.Trash, placement = IconPlacement.Leading)
                    Text("Delete")
                }
            }
            separator()
            close()
        }
    }
}
