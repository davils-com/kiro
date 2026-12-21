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
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogDescription
import com.davils.kiro.ui.components.dialog.DialogFooter
import com.davils.kiro.ui.components.dialog.DialogHeader
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text

private val terms: List<String> = listOf(
    "You may use the service for your own projects and for the projects of your team.",
    "You keep every right to the content you upload. We only store it to provide the service.",
    "We bill each workspace monthly. You can cancel at any time before the next billing period.",
    "We may suspend a workspace that puts the service or other customers at risk.",
    "We announce changes to these terms by email at least thirty days before they apply.",
    "The service is provided as it is. Our liability is limited to the fees of the last twelve months.",
)

@Composable
internal fun DialogScrollableDemo() {
    var isOpen by remember { mutableStateOf(false) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Read the terms") }
    Dialog(open = isOpen, onOpenChange = { open -> isOpen = open }) {
        DialogHeader {
            DialogTitle(text = "Terms of service")
            DialogDescription(text = "Read the terms before you continue.")
        }
        ScrollArea(modifier = Modifier.height(200.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                terms.forEach { paragraph -> Text(paragraph) }
            }
        }
        DialogFooter {
            Button(onClick = { isOpen = false }, variant = ButtonVariant.Outline) { Text("Decline") }
            Button(onClick = { isOpen = false }) { Text("Accept") }
        }
    }
}
