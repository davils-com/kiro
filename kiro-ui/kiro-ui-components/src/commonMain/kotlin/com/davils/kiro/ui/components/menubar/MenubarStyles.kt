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

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.menu.defaultMenuStyle
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MenubarStyle] of a [Menubar] for a theme.
 *
 * Register your own under [MenubarStyleKey] in the component styles of a theme to change every menubar.
 *
 * @since 1.0.0
 */
public fun interface MenubarStyles {
    /**
     * Returns the style of a menubar.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a menubar.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MenubarStyle

    /**
     * Holds the default menubar styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default menubar styles, derived from the colors, radii and typography of the theme, with the default menu
         * style for the menus.
         *
         * @since 1.0.0
         */
        public val Default: MenubarStyles = MenubarStyles(::defaultMenubarStyle)
    }
}

/**
 * The key of the menubar styles in the component styles of a theme, named `menubar`.
 *
 * @since 1.0.0
 */
public val MenubarStyleKey: StyleKey<MenubarStyles> = StyleKey(name = "menubar") { _ -> MenubarStyles.Default }

/**
 * Returns the menubar style of the current theme.
 *
 * @return the style that the [MenubarStyles] registered under [MenubarStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun menubarStyle(): MenubarStyle = MenubarStyleKey.current.resolve(theme)

internal fun defaultMenubarStyle(theme: Theme): MenubarStyle = MenubarStyle(
    height = theme.sizes.md.height,
    padding = theme.spacing(steps = 0.5f),
    gap = theme.spacing(steps = 0.5f),
    shape = RoundedCornerShape(theme.radii.lg),
    border = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
    triggerShape = RoundedCornerShape(theme.radii.sm),
    triggerHorizontalPadding = theme.spacing(steps = 1.5f),
    triggerVerticalPadding = theme.spacing(steps = 0.5f),
    triggerTextStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
    triggerActive = theme.colors.fill.soft,
    menuMinWidth = theme.spacing(steps = 36f),
    sideOffset = theme.spacing(steps = 2f),
    alignOffset = -theme.spacing(steps = 1f),
    menu = defaultMenuStyle(theme),
)
