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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.buttongroup.ButtonGroup
import com.davils.kiro.ui.components.buttongroup.ButtonGroupText
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

private const val PAGES: Int = 12

@Composable
internal fun ButtonGroupTextDemo() {
    var page by remember { mutableIntStateOf(1) }
    ButtonGroup {
        item {
            Button(
                onClick = { page -= 1 },
                modifier = Modifier.semantics { contentDescription = "Previous page" },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Icon,
                enabled = page > 1,
            ) { Icon(icon = Lucide.ChevronLeft, placement = IconPlacement.Inline) }
        }
        item { ButtonGroupText { Text("Page $page of $PAGES") } }
        item {
            Button(
                onClick = { page += 1 },
                modifier = Modifier.semantics { contentDescription = "Next page" },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Icon,
                enabled = page < PAGES,
            ) { Icon(icon = Lucide.ChevronRight, placement = IconPlacement.Inline) }
        }
    }
}
