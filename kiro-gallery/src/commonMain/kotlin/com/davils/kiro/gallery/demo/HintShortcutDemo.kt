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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.hint.Hint
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Italic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.Underline

private val actions: List<Triple<String, IconGraphic, List<String>>> = listOf(
    Triple("Italic", Lucide.Italic, listOf("Ctrl", "I")),
    Triple("Underline", Lucide.Underline, listOf("Ctrl", "U")),
    Triple("Copy formatting", Lucide.Copy, listOf("Ctrl", "Shift", "C")),
    Triple("Find in document", Lucide.Search, listOf("Ctrl", "F")),
)

@Composable
internal fun HintShortcutDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        actions.forEach { [name, icon, keys] ->
            Hint(text = name, keys = keys) {
                Button(
                    onClick = {},
                    modifier = Modifier.semantics { contentDescription = name },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.Icon,
                ) { Icon(icon = icon, placement = IconPlacement.Inline) }
            }
        }
    }
}
