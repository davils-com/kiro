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
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogDescription
import com.davils.kiro.ui.components.dialog.DialogFooter
import com.davils.kiro.ui.components.dialog.DialogHeader
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun DialogCustomCloseDemo() {
    var isOpen by remember { mutableStateOf(false) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Share") }
    Dialog(open = isOpen, onOpenChange = { open -> isOpen = open }, isCloseButtonShown = false) {
        DialogHeader {
            DialogTitle(text = "Share link")
            DialogDescription(text = "Anyone who has this link can view the document.")
        }
        Field {
            FieldLabel(text = "Link")
            Input(
                value = "https://example.com/documents/quarterly-report",
                onValueChange = {},
                options = InputOptions(isReadOnly = true),
            )
        }
        DialogFooter { Button(onClick = { isOpen = false }, variant = ButtonVariant.Secondary) { Text("Close") } }
    }
}
