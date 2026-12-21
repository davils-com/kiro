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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.buttongroup.ButtonGroup
import com.davils.kiro.ui.components.buttongroup.ButtonGroupSeparator
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ButtonGroupSplitDemo() {
    ButtonGroup {
        item { Button(onClick = {}) { Text("Merge pull request") } }
        item { ButtonGroupSeparator() }
        item {
            Button(
                onClick = {},
                modifier = Modifier.semantics { contentDescription = "More merge options" },
                size = ButtonSize.Icon,
            ) { Icon(icon = Lucide.ChevronDown, placement = IconPlacement.Inline) }
        }
    }
}
