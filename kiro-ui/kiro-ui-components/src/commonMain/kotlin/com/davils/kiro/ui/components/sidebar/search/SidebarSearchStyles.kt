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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonStyleKey
import com.davils.kiro.ui.components.inputgroup.InputGroupStyleKey
import com.davils.kiro.ui.components.sidebar.SidebarStyleKey
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.X

/**
 * Resolves the [SidebarSearchStyle] of a search of a sidebar for a theme.
 *
 * Register your own under [SidebarSearchStyleKey] in the component styles of a theme to change every search of a
 * sidebar.
 *
 * @since 1.0.0
 */
public fun interface SidebarSearchStyles {
    /**
     * Returns the style of a search of a sidebar.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the search.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SidebarSearchStyle

    /**
     * Holds the default styles of a search of a sidebar.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a search of a sidebar: an input group in the background color of the sidebar, a
         * ghost button with a cross that empties it and matches in bold.
         *
         * @since 1.0.0
         */
        public val Default: SidebarSearchStyles = SidebarSearchStyles(::defaultSidebarSearchStyle)
    }
}

/**
 * The key of the [SidebarSearchStyles] in the component styles of a theme, named `sidebar-search`.
 *
 * @since 1.0.0
 */
public val SidebarSearchStyleKey: StyleKey<SidebarSearchStyles> = StyleKey(
    name = "sidebar-search",
) { _ -> SidebarSearchStyles.Default }

/**
 * Returns the style of a search of a sidebar in the current theme.
 *
 * @return the style that the [SidebarSearchStyles] registered under [SidebarSearchStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sidebarSearchStyle(): SidebarSearchStyle = SidebarSearchStyleKey.current.resolve(theme)

internal fun defaultSidebarSearchStyle(theme: Theme): SidebarSearchStyle {
    val groups = theme.components.resolve(InputGroupStyleKey, theme)
    val buttons = theme.components.resolve(InputGroupButtonStyleKey, theme)
    val sidebars = theme.components.resolve(SidebarStyleKey, theme)
    val group = groups.resolve(theme)
    val container = StateValue(default = sidebars.resolve(theme).background)
    val small = theme.spacing(steps = 1f)
    return SidebarSearchStyle(
        field = group.copy(colors = group.colors.copy(container = container)),
        searchIcon = Lucide.Search,
        clearButton = buttons.resolve(theme, ButtonVariant.Ghost, InputGroupButtonSize.IconXs),
        clearIcon = Lucide.X,
        clearLabel = ComponentTexts.autocomplete.clear.text(theme.formats),
        match = SpanStyle(fontWeight = FontWeight.Bold),
        pathStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        pathColor = theme.colors.content.subtle,
        pathSeparator = " \u203A ",
        hitPadding = small,
        gap = small,
        emptyStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        emptyColor = theme.colors.content.subtle,
        emptyPadding = theme.spacing(steps = 2f),
    )
}
