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
import com.davils.kiro.ui.components.limelightnav.LimelightNav
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Compass
import com.davils.kiro.ui.icons.lucide.House
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquare
import com.davils.kiro.ui.icons.lucide.User

@Composable
internal fun LimelightNavIconsDemo() {
    var place by remember { mutableStateOf("home") }
    LimelightNav(selected = place, onSelectedChange = { chosen -> place = chosen }) {
        item(value = "home", label = "Home") { Icon(icon = Lucide.House, contentDescription = null) }
        item(value = "explore", label = "Explore") { Icon(icon = Lucide.Compass, contentDescription = null) }
        item(value = "messages", label = "Messages") { Icon(icon = Lucide.MessageSquare, contentDescription = null) }
        item(value = "alerts", label = "Notifications") { Icon(icon = Lucide.Bell, contentDescription = null) }
        item(value = "profile", label = "Profile") { Icon(icon = Lucide.User, contentDescription = null) }
    }
}
