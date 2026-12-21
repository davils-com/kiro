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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.linkoverlay.LinkBox
import com.davils.kiro.ui.components.linkoverlay.LinkOverlay
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Bookmark
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun LinkOverlayActionsDemo() {
    var opened by remember { mutableIntStateOf(0) }
    var isSaved by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LinkBox(modifier = Modifier.width(360.dp)) {
            LinkOverlay(text = "Kiro 1.0", onClick = { opened += 1 })
            Text("Themed components for Compose Multiplatform on the desktop and in the browser.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { isSaved = !isSaved }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                    Icon(icon = Lucide.Bookmark, placement = IconPlacement.Leading)
                    Text("Saved".takeIf { isSaved } ?: "Save")
                }
                Button(onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Share") }
            }
        }
        Text("Opened $opened times")
    }
}
