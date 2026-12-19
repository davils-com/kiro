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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.shell.internal.Toolbar
import com.davils.kiro.application.addon.navigation.widget.BackButton
import com.davils.kiro.application.addon.navigation.widget.ForwardButton
import com.davils.kiro.application.addon.navigation.widget.HistoryBreadcrumb
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.core.focus.focusRegion

/**
 * The shell with the menu [menu] in a [MenuSidebar] on the start side and, beside it, a toolbar with the trigger of the
 * sidebar, the back and forward buttons and the [HistoryBreadcrumb] above the outlet. A window that does not show
 * [menu] gets the toolbar and the outlet alone.
 *
 * Immutable.
 *
 * @property menu the key of the menu of the sidebar.
 * @property style the look of the shell, or `null` for the shell style of the theme.
 * @since 1.0.0
 */
public class SidebarShell(public val menu: MenuKey, public val style: ShellStyle? = null) : Shell {
    @Composable
    override fun ShellScope.Content() {
        val resolved = style ?: shellStyle()
        val tree = menu(menu)
        SidebarProvider(state = remember { SidebarState() }, modifier = Modifier.background(resolved.background)) {
            tree?.let { found -> MenuSidebar(menu = found, modifier = Modifier.focusRegion()) }
            SidebarInset {
                Toolbar(style = resolved) {
                    if (tree != null) SidebarTrigger()
                    BackButton(pages = pages)
                    ForwardButton(pages = pages)
                    HistoryBreadcrumb(pages = pages)
                }
                Outlet(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .focusRegion(),
                )
            }
        }
    }

    override fun equals(other: Any?): Boolean = other is SidebarShell && other.menu == menu && other.style == style

    override fun hashCode(): Int = listOf(menu, style).hashCode()

    override fun toString(): String = "SidebarShell(${menu.id}, isStyled=${style != null})"
}
