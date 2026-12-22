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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.navigationmenu.NavigationMenu
import com.davils.kiro.ui.components.navigationmenu.NavigationMenuLink
import com.davils.kiro.ui.components.text.Text

private val components: List<Pair<String, String>> = listOf(
    "Alert Dialog" to "A modal dialog that asks for a confirmation.",
    "Hover Card" to "A preview of the content behind a link.",
    "Tooltip" to "A short label for the control under the pointer.",
)

@Composable
internal fun NavigationMenuPanelDemo() {
    NavigationMenu {
        item(label = "Components", width = 320.dp) {
            components.forEach { [title, description] ->
                NavigationMenuLink(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text(title)
                    Text(description, color = theme.colors.content.subtle)
                }
            }
        }
        link(label = "Documentation", onClick = {})
    }
}
