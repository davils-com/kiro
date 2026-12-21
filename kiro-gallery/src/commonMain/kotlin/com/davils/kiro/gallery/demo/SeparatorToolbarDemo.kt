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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Italic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Redo
import com.davils.kiro.ui.icons.lucide.Underline
import com.davils.kiro.ui.icons.lucide.Undo

@Composable
internal fun SeparatorToolbarDemo() {
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tool(icon = Lucide.Undo, name = "Undo")
        Tool(icon = Lucide.Redo, name = "Redo")
        Separator(modifier = Modifier.padding(vertical = 6.dp), orientation = Orientation.Vertical)
        Tool(icon = Lucide.Italic, name = "Italic")
        Tool(icon = Lucide.Underline, name = "Underline")
    }
}

@Composable
private fun Tool(icon: IconGraphic, name: String) {
    Button(
        onClick = {},
        modifier = Modifier.semantics { contentDescription = name },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Icon,
    ) { Icon(icon = icon, placement = IconPlacement.Inline) }
}
