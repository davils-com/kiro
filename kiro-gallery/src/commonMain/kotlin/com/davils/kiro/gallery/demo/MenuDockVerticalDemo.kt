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

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.menudock.MenuDock
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Archive
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Inbox
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Send
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun MenuDockVerticalDemo() {
    var folder by remember { mutableStateOf("inbox") }
    MenuDock(
        selected = folder,
        onSelectedChange = { chosen -> folder = chosen },
        modifier = Modifier.widthIn(min = 220.dp),
        orientation = Orientation.Vertical,
    ) {
        item(value = "inbox", label = "Inbox") { Icon(icon = Lucide.Inbox, contentDescription = null) }
        item(value = "drafts", label = "Drafts") { Icon(icon = Lucide.FileText, contentDescription = null) }
        item(value = "sent", label = "Sent") { Icon(icon = Lucide.Send, contentDescription = null) }
        item(value = "archive", label = "Archive") { Icon(icon = Lucide.Archive, contentDescription = null) }
        item(value = "trash", label = "Trash", enabled = false) { Icon(icon = Lucide.Trash, contentDescription = null) }
    }
}
