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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.shell.internal.Toolbar
import com.davils.kiro.application.addon.navigation.shell.internal.itemsOf
import com.davils.kiro.application.addon.navigation.widget.BackButton
import com.davils.kiro.application.addon.navigation.widget.ForwardButton
import com.davils.kiro.application.addon.navigation.widget.internal.activeIdOf
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.launch

/**
 * The shell with a toolbar of the back and forward buttons and the items of the menu [menu] as `Tabs`, above the
 * outlet. The items of the groups of the menu become tabs in their order; actions and separators are left out. The tab
 * of the active item is selected, and selecting a tab navigates through `MenuTree.select`. A window that does not show
 * [menu] gets the buttons and the outlet alone.
 *
 * Immutable.
 *
 * @property menu the key of the menu of the tabs.
 * @property style the look of the shell, or `null` for the shell style of the theme.
 * @since 1.0.0
 */
public class TabbedShell(public val menu: MenuKey, public val style: ShellStyle? = null) : Shell {
    @Composable
    override fun ShellScope.Content() {
        val resolved = style ?: shellStyle()
        val tree = menu(menu)
        Column(modifier = Modifier.fillMaxSize().background(resolved.background)) {
            Toolbar(style = resolved) {
                BackButton(pages = pages)
                ForwardButton(pages = pages)
                tree?.let { found -> MenuTabs(menu = found) }
            }
            Outlet(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .focusRegion(),
            )
        }
    }

    override fun equals(other: Any?): Boolean = other is TabbedShell && other.menu == menu && other.style == style

    override fun hashCode(): Int = listOf(menu, style).hashCode()

    override fun toString(): String = "TabbedShell(${menu.id}, isStyled=${style != null})"
}

@Composable
private fun MenuTabs(menu: MenuTree) {
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val items = itemsOf(nodes)
    val selected = activeIdOf(nodes).orEmpty()
    Tabs(
        selected = selected,
        onSelectedChange = { id ->
            val item = items.firstOrNull { found -> found.id == id && found.isEnabled }
            item?.let { found -> scope.launch { val _ = menu.select(found) } }
        },
    ) {
        items.forEach { item -> tab(value = item.id, enabled = item.isEnabled) { Text(item.label.text()) } }
    }
}
