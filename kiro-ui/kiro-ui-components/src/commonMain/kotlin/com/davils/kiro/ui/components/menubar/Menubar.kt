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

package com.davils.kiro.ui.components.menubar

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.menubar.internal.MenubarMenus
import com.davils.kiro.ui.components.menubar.internal.MenubarRow
import com.davils.kiro.ui.components.menubar.internal.MenubarScopeImpl
import com.davils.kiro.ui.components.menubar.internal.menubarWidthOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.translation.text

/**
 * A row of menu triggers, each opening a dropdown menu below it.
 *
 * Once a menu is open, moving the pointer over another trigger opens its menu instead. The arrow keys move between the
 * triggers and the open menus, following the layout direction. With [menubarKeys] on the window around it, Alt and F10
 * move the focus into the menubar, and Alt with the letter of a menu opens it.
 *
 * With [MenubarOptions.collapse] one button takes the place of the menus where they do not fit, and holds them as
 * submenus. All menus close when the window loses the focus.
 *
 * @param modifier the modifier of the menubar.
 * @param variant the variant, which decides whether a border surrounds the triggers.
 * @param state the connection to the window around the menubar.
 * @param options how the menubar behaves.
 * @param style the look of the menubar, its triggers and its menus.
 * @param onLeave called when the user is done with the menubar: an entry was chosen, the menus were closed by a press
 * outside of them, or Escape, Alt or F10 ended the work in it. Move the focus back to where the user was before.
 * @param content declares the menus of the menubar with [MenubarScope.menu].
 * @since 1.0.0
 */
@Composable
public fun Menubar(
    modifier: Modifier = Modifier,
    variant: MenubarVariant = MenubarVariant.Default,
    state: MenubarState = rememberMenubarState(),
    options: MenubarOptions = MenubarOptions(),
    style: MenubarStyle = menubarStyle(variant),
    onLeave: () -> Unit = {},
    content: MenubarScope.() -> Unit,
) {
    val menus = MenubarScopeImpl(options.isClosedByMarks).apply(content).menus
    val label = options.collapsedLabel ?: ComponentTexts.menubar.menus.text()
    when (options.collapse) {
        MenubarCollapse.Never, MenubarCollapse.Always -> {
            val collapsed = label.takeIf { options.collapse == MenubarCollapse.Always }
            MenubarRow(
                menus = MenubarMenus(all = menus, options = options, collapsedLabel = collapsed),
                state = state,
                options = options,
                style = style,
                onLeave = onLeave,
                modifier = modifier,
            )
        }

        MenubarCollapse.WhenNarrow -> {
            val needed = menubarWidthOf(menus = menus, style = style)
            BoxWithConstraints(modifier = modifier) {
                val collapsed = label.takeIf { constraints.maxWidth < needed }
                MenubarRow(
                    menus = MenubarMenus(all = menus, options = options, collapsedLabel = collapsed),
                    state = state,
                    options = options,
                    style = style,
                    onLeave = onLeave,
                )
            }
        }
    }
}
