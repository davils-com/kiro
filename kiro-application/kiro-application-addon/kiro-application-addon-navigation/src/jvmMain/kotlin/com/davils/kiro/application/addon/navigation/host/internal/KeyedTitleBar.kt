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

package com.davils.kiro.application.addon.navigation.host.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostState
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutKeys
import com.davils.kiro.ui.components.menubar.MenubarState
import com.davils.kiro.ui.components.menubar.menubarKeys
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope

internal class KeyedTitleBar(
    private val bar: WindowTitleBarScope,
    private val keys: ShortcutHostState,
    private val menus: MenubarState,
    private val gap: Dp,
) : WindowTitleBarScope by bar {
    override fun menu(content: @Composable RowScope.() -> Unit) {
        bar.menu { Keyed(content) }
    }

    override fun start(content: @Composable RowScope.() -> Unit) {
        bar.start { Keyed(content) }
    }

    override fun center(content: @Composable RowScope.() -> Unit) {
        bar.center { Keyed(content) }
    }

    override fun end(content: @Composable RowScope.() -> Unit) {
        bar.end { Keyed(content) }
    }

    @Composable
    private fun Keyed(content: @Composable RowScope.() -> Unit) {
        Row(
            modifier = Modifier.menubarKeys(menus).shortcutKeys(keys),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
