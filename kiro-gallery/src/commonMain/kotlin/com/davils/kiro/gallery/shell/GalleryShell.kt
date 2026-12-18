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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.gallery.navigation.DemoMenu
import com.davils.kiro.gallery.navigation.MainWindow
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.rememberSidebarState
import kotlinx.coroutines.launch

internal class GalleryShell(private val appearance: Appearance, private val windows: WindowRouter) : Shell {
    @Composable
    override fun ShellScope.Content() {
        val scope = rememberCoroutineScope()
        val menu = menu(DemoMenu)
        val onNewWindow = {
            val stack = pages.stack.value
            val route = stack.page?.route
            val _ = scope.launch { val _ = windows.open(kind = MainWindow, route = route) }
        }
        SidebarProvider(state = rememberSidebarState(), modifier = Modifier.background(theme.colors.background)) {
            menu?.let { found -> GallerySidebar(menu = found, pages = pages, appearance = appearance) }
            SidebarInset {
                GalleryHeader(pages = pages, onNewWindow = onNewWindow)
                Separator()
                Outlet(modifier = Modifier.weight(1f))
            }
        }
    }

    override fun toString(): String = "GalleryShell(isDark=${appearance.isDark})"
}
