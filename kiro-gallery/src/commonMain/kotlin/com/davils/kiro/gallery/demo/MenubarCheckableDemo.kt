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
import com.davils.kiro.ui.components.menubar.Menubar

private val profiles: List<String> = listOf("Andy", "Benoit", "Luis")

@Composable
internal fun MenubarCheckableDemo() {
    var isBookmarksBarShown by remember { mutableStateOf(false) }
    var isFullUrlShown by remember { mutableStateOf(true) }
    var profile by remember { mutableStateOf("Benoit") }
    Menubar {
        menu(label = "View") {
            checkbox(
                label = "Always show bookmarks bar",
                checked = isBookmarksBarShown,
                onCheckedChange = { checked -> isBookmarksBarShown = checked },
            )
            checkbox(
                label = "Always show full URLs",
                checked = isFullUrlShown,
                onCheckedChange = { checked -> isFullUrlShown = checked },
            )
            separator()
            item(label = "Reload", onClick = {}, shortcut = "Ctrl+R", isInset = true)
            item(label = "Toggle fullscreen", onClick = {}, isInset = true)
        }
        menu(label = "Profiles") {
            profiles.forEach { name ->
                radio(label = name, value = name, selected = profile, onSelect = { chosen -> profile = chosen })
            }
            separator()
            item(label = "Edit profiles", onClick = {}, isInset = true)
        }
    }
}
