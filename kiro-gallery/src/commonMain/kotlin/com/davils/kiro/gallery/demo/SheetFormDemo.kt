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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.components.sheet.SheetDescription
import com.davils.kiro.ui.components.sheet.SheetFooter
import com.davils.kiro.ui.components.sheet.SheetHeader
import com.davils.kiro.ui.components.sheet.SheetTitle
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SheetFormDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Ada Lovelace") }
    var username by remember { mutableStateOf("@ada") }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Edit profile") }
    Sheet(open = isOpen, onOpenChange = { open -> isOpen = open }) {
        SheetHeader {
            SheetTitle(text = "Edit profile")
            SheetDescription(text = "Make changes to your profile here. Click save when you are done.")
        }
        FieldGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
            Field {
                FieldLabel(text = "Name")
                Input(value = name, onValueChange = { typed -> name = typed })
            }
            Field {
                FieldLabel(text = "Username")
                Input(value = username, onValueChange = { typed -> username = typed })
            }
        }
        SheetFooter {
            Button(onClick = { isOpen = false }) { Text("Save changes") }
            Button(onClick = { isOpen = false }, variant = ButtonVariant.Outline) { Text("Cancel") }
        }
    }
}
