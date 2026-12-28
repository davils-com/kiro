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

package com.davils.kiro.ui.components.tooltip

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.primitive.overlay.popoverPanel
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlin.time.Duration

/**
 * Derives the [TooltipStyle] from the tokens of a theme.
 *
 * Register an implementation for [TooltipStyleKey] in the components of a theme to change the style of every tooltip.
 *
 * @since 1.0.0
 */
public fun interface TooltipStyles {
    /**
     * Returns the style of a tooltip under a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tooltip.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TooltipStyle

    /**
     * Holds the default tooltip styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tooltip styles, derived from the colors, the radii and the typography of a theme, without delays.
         *
         * @since 1.0.0
         */
        public val Default: TooltipStyles = TooltipStyles(::defaultTooltipStyle)
    }
}

/**
 * The key of the tooltip styles in the components of a theme; its default is [TooltipStyles.Default].
 *
 * @since 1.0.0
 */
public val TooltipStyleKey: StyleKey<TooltipStyles> = StyleKey(name = "tooltip") { _ -> TooltipStyles.Default }

/**
 * Returns the tooltip style of the current theme, with the overrides of the theme for [TooltipStyleKey].
 *
 * @return the style of a tooltip.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tooltipStyle(): TooltipStyle = TooltipStyleKey.current.resolve(theme)

internal fun defaultTooltipStyle(theme: Theme): TooltipStyle {
    val panel = theme.popoverPanel()
    return TooltipStyle(
        container = panel.container,
        content = panel.content,
        border = panel.ring,
        shadow = panel.shadow,
        shape = RoundedCornerShape(theme.radii.md),
        horizontalPadding = theme.spacing(steps = 3f),
        verticalPadding = theme.spacing(steps = 1.5f),
        textStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        maxWidth = theme.spacing(steps = 80f),
        gap = theme.spacing(steps = 1.5f),
        arrowSize = theme.spacing(steps = 2.5f),
        arrowRadius = theme.radii.xs2,
        openDelay = Duration.ZERO,
        closeDelay = Duration.ZERO,
        arrowInset = theme.spacing(steps = 0.5f),
    )
}
