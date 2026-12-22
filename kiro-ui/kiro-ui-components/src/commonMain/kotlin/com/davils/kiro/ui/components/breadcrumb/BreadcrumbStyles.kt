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

package com.davils.kiro.ui.components.breadcrumb

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Ellipsis
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Resolves the [BreadcrumbStyle] of a [Breadcrumb] for a theme.
 *
 * Register your own under [BreadcrumbStyleKey] in the component styles of a theme to change every breadcrumb.
 *
 * @since 1.0.0
 */
public fun interface BreadcrumbStyles {
    /**
     * Returns the style of a breadcrumb.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a breadcrumb.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): BreadcrumbStyle

    /**
     * Holds the default breadcrumb styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default breadcrumb styles, derived from the colors, radii and typography of the theme, with a chevron as
         * separator.
         *
         * @since 1.0.0
         */
        public val Default: BreadcrumbStyles = BreadcrumbStyles(::defaultBreadcrumbStyle)
    }
}

internal val LocalBreadcrumbStyle: ProvidableCompositionLocal<BreadcrumbStyle?> = staticCompositionLocalOf { null }

/**
 * Returns the style of the [Breadcrumb] this is called in, or outside of one the breadcrumb style of the current theme.
 *
 * @return the style of the surrounding breadcrumb, or the one that the [BreadcrumbStyles] registered under
 * [BreadcrumbStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun breadcrumbStyle(): BreadcrumbStyle =
    LocalBreadcrumbStyle.current ?: BreadcrumbStyleKey.current.resolve(theme)

internal fun defaultBreadcrumbStyle(theme: Theme): BreadcrumbStyle = BreadcrumbStyle(
    gap = theme.spacing(steps = 1.5f),
    itemGap = theme.spacing(steps = 1f),
    textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
    color = theme.colors.content.subtle,
    hoverColor = theme.colors.content.strong,
    pageColor = theme.colors.content.strong,
    separatorIcon = Lucide.ChevronRight,
    separatorSize = theme.sizes.sm.icon,
    ellipsisIcon = Lucide.Ellipsis,
    ellipsisSize = theme.sizes.md.icon,
    ellipsisBox = theme.spacing(steps = 5f),
    ellipsisShape = RoundedCornerShape(theme.radii.md),
    ellipsisHover = theme.colors.fill.hover,
)

/**
 * The key of the breadcrumb styles in the component styles of a theme, named `breadcrumb`.
 *
 * @since 1.0.0
 */
public val BreadcrumbStyleKey: StyleKey<BreadcrumbStyles> = StyleKey(
    name = "breadcrumb",
) { _ -> BreadcrumbStyles.Default }
