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

package com.davils.kiro.application.addon.navigation.bench

import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.KeyModifier
import com.davils.kiro.application.addon.navigation.menu.shortcut
import com.davils.kiro.application.addon.navigation.stack.navigate
import kotlinx.coroutines.flow.MutableStateFlow

internal val menuNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home, ServerPage, Picker, Drawer, Editor, Reports)
    menu(Primary) {
        item(destination = Home, label = "Home", icon = IconKey("house"), badge = MutableStateFlow(Badge.Count(3)))
        action(
            id = "open.picker",
            label = "Pick",
            icon = IconKey("list"),
            shortcut = shortcut("P", KeyModifier.Alt),
            onSelect = { pages -> val _ = pages.navigate(Picker, PickerRoute) {} },
        )
        separator()
        group(label = "Servers", icon = ServerIcon) {
            item(ServerRoute(id = 1), label = SERVER_ONE, shortcut = ServerShortcut)
            separator()
            item(Reports, label = "Reports", badge = MutableStateFlow(Badge.Text("new")))
            group(label = "More") {
                item(ServerRoute(id = 2), label = "Server two", badge = MutableStateFlow(Badge.Dot))
                separator()
                action(
                    id = "open.drawer",
                    label = "Open drawer",
                    onSelect = { pages -> val _ = pages.navigate(Drawer, DrawerRoute) {} },
                )
            }
        }
    }
    menu(Secondary) {
        item(Editor, label = "Edit", shortcut = shortcut("E", KeyModifier.Primary))
    }
}
