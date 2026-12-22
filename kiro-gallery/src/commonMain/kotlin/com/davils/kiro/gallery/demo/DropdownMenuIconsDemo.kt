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
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Cloud
import com.davils.kiro.ui.icons.lucide.CreditCard
import com.davils.kiro.ui.icons.lucide.LogOut
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Settings
import com.davils.kiro.ui.icons.lucide.Trash
import com.davils.kiro.ui.icons.lucide.User
import com.davils.kiro.ui.icons.lucide.UserPlus

@Composable
internal fun DropdownMenuIconsDemo() {
    var isOpen by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { open -> isOpen = open },
        trigger = { Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("My account") } },
    ) {
        label(text = "My account")
        item(label = "Profile", onClick = {}, icon = Lucide.User, shortcut = "Ctrl+P")
        item(label = "Billing", onClick = {}, icon = Lucide.CreditCard, shortcut = "Ctrl+B")
        item(label = "Settings", onClick = {}, icon = Lucide.Settings, shortcut = "Ctrl+,")
        separator()
        item(label = "Invite users", onClick = {}, icon = Lucide.UserPlus)
        item(label = "API", onClick = {}, enabled = false, icon = Lucide.Cloud)
        separator()
        sub(label = "Danger zone", icon = Lucide.Trash, variant = MenuItemVariant.Destructive) {
            item(label = "Delete account", onClick = {}, variant = MenuItemVariant.Destructive)
        }
        item(label = "Log out", onClick = {}, icon = Lucide.LogOut, variant = MenuItemVariant.Destructive)
    }
}
