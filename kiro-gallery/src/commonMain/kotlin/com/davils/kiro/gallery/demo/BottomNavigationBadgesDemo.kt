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
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigation
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Archive
import com.davils.kiro.ui.icons.lucide.Calendar
import com.davils.kiro.ui.icons.lucide.Inbox
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Users

@Composable
internal fun BottomNavigationBadgesDemo() {
    var folder by remember { mutableStateOf("inbox") }
    BottomNavigation(selected = folder, onSelectedChange = { chosen -> folder = chosen }) {
        item(value = "inbox", label = "Inbox, 12 unread", badge = { Badge { Text("12") } }) {
            Icon(icon = Lucide.Inbox, contentDescription = null)
        }
        item(value = "calendar", label = "Calendar") { Icon(icon = Lucide.Calendar, contentDescription = null) }
        item(value = "people", label = "People") { Icon(icon = Lucide.Users, contentDescription = null) }
        item(value = "archive", label = "Archive", enabled = false) {
            Icon(icon = Lucide.Archive, contentDescription = null)
        }
    }
}
