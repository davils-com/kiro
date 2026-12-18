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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.gallery.demo.mail.MailDesk
import com.davils.kiro.gallery.demo.mail.MailMenu
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState

@Composable
internal fun MenuSidebarDemo() {
    MailDesk { router, window ->
        val menu = remember(window) { router.menuOf(window = window, key = MailMenu) }
        SidebarProvider(state = remember { SidebarState() }) {
            menu?.let { found -> MenuSidebar(menu = found, collapsible = SidebarCollapsible.None) }
            SidebarInset { Outlet(pages = window.pages, modifier = Modifier.padding(16.dp)) }
        }
    }
}
