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
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Eye
import com.davils.kiro.ui.icons.lucide.EyeOff
import com.davils.kiro.ui.icons.lucide.Lock
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun InputGroupButtonsDemo() {
    var password by remember { mutableStateOf("") }
    var isShown by remember { mutableStateOf(false) }
    InputGroup(modifier = Modifier.width(360.dp)) {
        addon { Icon(icon = Lucide.Lock, contentDescription = null) }
        input(
            value = password,
            onValueChange = { typed -> password = typed },
            placeholder = "Password",
            options = InputOptions(isSecure = !isShown),
        )
        addon(align = InputGroupAlign.InlineEnd) {
            InputGroupButton(
                onClick = { isShown = !isShown },
                modifier = Modifier.semantics {
                    contentDescription = "Hide password".takeIf { isShown } ?: "Show password"
                },
                size = InputGroupButtonSize.IconXs,
            ) { Icon(icon = Lucide.EyeOff.takeIf { isShown } ?: Lucide.Eye, placement = IconPlacement.Inline) }
        }
    }
}
