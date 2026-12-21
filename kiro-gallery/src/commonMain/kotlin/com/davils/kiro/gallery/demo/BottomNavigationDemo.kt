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
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigation
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bookmark
import com.davils.kiro.ui.icons.lucide.CircleUser
import com.davils.kiro.ui.icons.lucide.House
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search

@Composable
internal fun BottomNavigationDemo() {
    var place by remember { mutableStateOf("home") }
    BottomNavigation(selected = place, onSelectedChange = { chosen -> place = chosen }) {
        item(value = "home", label = "Home") { Icon(icon = Lucide.House, contentDescription = null) }
        item(value = "search", label = "Search") { Icon(icon = Lucide.Search, contentDescription = null) }
        item(value = "saved", label = "Saved") { Icon(icon = Lucide.Bookmark, contentDescription = null) }
        item(value = "profile", label = "Profile") { Icon(icon = Lucide.CircleUser, contentDescription = null) }
    }
}
