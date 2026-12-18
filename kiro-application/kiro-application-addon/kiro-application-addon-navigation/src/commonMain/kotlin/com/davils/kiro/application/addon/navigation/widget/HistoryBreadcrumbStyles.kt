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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val MAX_ITEMS: Int = 4

/**
 * Resolves the [HistoryBreadcrumbStyle] of a [HistoryBreadcrumb] for a theme.
 *
 * Register your own under [HistoryBreadcrumbStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface HistoryBreadcrumbStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): HistoryBreadcrumbStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the breadcrumb style of the theme, folding after four pages.
         *
         * @since 1.0.0
         */
        public val Default: HistoryBreadcrumbStyles = HistoryBreadcrumbStyles(::defaultHistoryBreadcrumbStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @return the style that the [HistoryBreadcrumbStyles] registered under [HistoryBreadcrumbStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun historyBreadcrumbStyle(): HistoryBreadcrumbStyle = HistoryBreadcrumbStyleKey.current.resolve(Theme.current)

internal fun defaultHistoryBreadcrumbStyle(theme: Theme): HistoryBreadcrumbStyle {
    val breadcrumbs = theme.components.resolve(key = BreadcrumbStyleKey, theme = theme)
    return HistoryBreadcrumbStyle(breadcrumb = breadcrumbs.resolve(theme), maxItems = MAX_ITEMS)
}

/**
 * The key of the styles in the component styles of a theme, named `history-breadcrumb`.
 *
 * @since 1.0.0
 */
public val HistoryBreadcrumbStyleKey: StyleKey<HistoryBreadcrumbStyles> = StyleKey(
    name = "history-breadcrumb",
) { _ -> HistoryBreadcrumbStyles.Default }
