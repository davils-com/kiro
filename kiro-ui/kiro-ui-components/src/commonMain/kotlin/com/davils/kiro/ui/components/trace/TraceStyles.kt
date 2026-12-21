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

package com.davils.kiro.ui.components.trace

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.collapsible.defaultCollapsibleStyle
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

private const val PENDING_ALPHA: Float = 0.9f
private const val SHIMMER_MILLIS: Int = 2000

/**
 * Derives the [TraceStyle] from the tokens of a theme.
 *
 * Register an implementation for [TraceStyleKey] in the components of a theme to change the style of every trace.
 *
 * @since 1.0.0
 */
public fun interface TraceStyles {
    /**
     * Returns the style of a trace under a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a trace.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TraceStyle

    /**
     * Holds the default trace styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default trace styles, derived from the colors, the radii, the typography, the focus ring and the
         * collapsible
         * style of a theme.
         *
         * @since 1.0.0
         */
        public val Default: TraceStyles = TraceStyles(::defaultTraceStyle)
    }
}

/**
 * The key of the trace styles in the components of a theme; its default is [TraceStyles.Default].
 *
 * @since 1.0.0
 */
public val TraceStyleKey: StyleKey<TraceStyles> = StyleKey(name = "trace") { _ -> TraceStyles.Default }

/**
 * Returns the trace style of the current theme, with the overrides of the theme for [TraceStyleKey].
 *
 * @return the style of a trace.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun traceStyle(): TraceStyle = TraceStyleKey.current.resolve(theme)

internal fun defaultTraceStyle(theme: Theme): TraceStyle {
    val colors = theme.colors
    val sm = theme.typography.scale.sm
    return TraceStyle(
        gap = theme.spacing(steps = 2f),
        lineGap = theme.spacing(steps = 2f),
        textStyle = theme.textStyleOf(size = sm),
        color = colors.content.subtle,
        hoverColor = colors.content.strong,
        errorColor = colors.status.critical.content,
        pendingAlpha = PENDING_ALPHA,
        descriptionColor = colors.content.subtle,
        iconSize = theme.sizes.md.icon,
        shape = RoundedCornerShape(theme.radii.md),
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        chevron = Lucide.ChevronRight,
        contentStyle = theme.textStyleOf(size = sm, lineHeight = theme.typography.leading.relaxed),
        contentBorder = colors.stroke.default,
        contentIndent = theme.spacing(steps = 1.75f),
        contentPadding = theme.spacing(steps = 4f),
        shimmerColor = colors.content.strong,
        shimmerMillis = SHIMMER_MILLIS,
        motion = defaultCollapsibleStyle(theme),
    )
}
