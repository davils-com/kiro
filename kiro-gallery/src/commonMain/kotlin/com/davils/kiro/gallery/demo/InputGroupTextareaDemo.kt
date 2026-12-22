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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Paperclip

@Composable
internal fun InputGroupTextareaDemo() {
    var message by remember { mutableStateOf("") }
    InputGroup(modifier = Modifier.width(400.dp)) {
        textarea(value = message, onValueChange = { typed -> message = typed }, placeholder = "Write a reply")
        addon(align = InputGroupAlign.BlockEnd, arrangement = Arrangement.SpaceBetween) {
            InputGroupButton(
                onClick = {},
                modifier = Modifier.semantics { contentDescription = "Attach a file" },
                variant = ButtonVariant.Outline,
                size = InputGroupButtonSize.IconSm,
            ) { Icon(icon = Lucide.Paperclip, placement = IconPlacement.Inline) }
            InputGroupButton(
                onClick = { message = "" },
                variant = ButtonVariant.Default,
                size = InputGroupButtonSize.Sm,
                enabled = message.isNotBlank(),
            ) { Text("Send") }
        }
    }
}
