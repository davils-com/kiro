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
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.navigationmenu.NavigationMenu
import com.davils.kiro.ui.icons.lucide.CreditCard
import com.davils.kiro.ui.icons.lucide.LogOut
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User
import com.davils.kiro.ui.icons.lucide.Users

@Composable
internal fun NavigationMenuActionsDemo() {
    NavigationMenu {
        link(label = "Dashboard", onClick = {}, isActive = true)
        menu(label = "Account") {
            item(label = "Profile", onClick = {}, icon = Lucide.User)
            item(label = "Billing", onClick = {}, icon = Lucide.CreditCard)
            sub(label = "Switch team", icon = Lucide.Users) {
                item(label = "Design", onClick = {})
                item(label = "Engineering", onClick = {})
            }
            separator()
            item(label = "Log out", onClick = {}, icon = Lucide.LogOut, variant = MenuItemVariant.Destructive)
        }
    }
}
