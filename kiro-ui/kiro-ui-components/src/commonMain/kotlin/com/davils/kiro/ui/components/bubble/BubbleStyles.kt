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

package com.davils.kiro.ui.components.bubble

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.darkAware
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.mix
import com.davils.kiro.ui.core.color.toColor
import com.davils.kiro.ui.core.color.toOklch
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val HALF: Float = 0.5f
private const val HOVER: Float = 0.8f
private const val SHADE: Float = 0.05f
private const val INPUT: Float = 0.3f
private const val MAX_WIDTH: Float = 0.8f
private const val OVERLAP: Float = 0.75f

private val paints: Map<BubbleVariant, (Theme) -> BubblePaint> = mapOf(
    BubbleVariant.Default to { theme ->
        val colors = theme.colors
        BubblePaint(
            container = colors.accent.solid,
            content = colors.accent.onSolid,
            hover = colors.accent.solid.copy(alpha = HOVER),
        )
    },
    BubbleVariant.Secondary to { theme ->
        val colors = theme.colors
        BubblePaint(
            container = colors.fill.soft,
            content = colors.content.strong,
            hover = colors.fill.soft.mix(colors.content.strong, SHADE),
        )
    },
    BubbleVariant.Muted to { theme ->
        val colors = theme.colors
        BubblePaint(
            container = colors.fill.soft,
            content = colors.content.strong,
            hover = colors.fill.soft.mix(colors.content.strong, SHADE),
        )
    },
    BubbleVariant.Tinted to { theme ->
        BubblePaint(
            container = theme.tint(light = 0.93, dark = 0.3, chroma = 0.4),
            content = theme.colors.content.strong,
            hover = theme.tint(light = 0.88, dark = 0.35, chroma = 0.5),
        )
    },
    BubbleVariant.Outline to { theme ->
        val colors = theme.colors
        val hover = theme.inputTint(INPUT).takeIf { theme.isDark } ?: colors.fill.soft
        BubblePaint(container = colors.surface.canvas, content = colors.content.strong, hover = hover)
    },
    BubbleVariant.Ghost to { theme ->
        val colors = theme.colors
        val soft = colors.fill.soft
        val hover = soft.copy(alpha = HALF).takeIf { theme.isDark } ?: soft
        BubblePaint(container = Color.Transparent, content = colors.content.strong, hover = hover)
    },
    BubbleVariant.Destructive to { theme ->
        val destructive = theme.colors.status.critical.content
        BubblePaint(
            container = destructive.copy(alpha = theme.darkAware(light = 0.1f, dark = 0.2f)),
            content = theme.tintedDestructive(),
            hover = destructive.copy(alpha = theme.darkAware(light = 0.2f, dark = 0.25f)),
        )
    },
)

/**
 * Derives the [BubbleStyle] of a [Bubble] of a variant from a theme; the value of [BubbleStyleKey] in the component
 * styles of a theme.
 *
 * @since 1.0.0
 */
public fun interface BubbleStyles {
    /**
     * Returns the style of a [Bubble] of a variant for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant of the bubble.
     * @return the style of the bubble.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: BubbleVariant): BubbleStyle

    /**
     * Holds the default styles of a [Bubble].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a [Bubble], derived only from the tokens of the theme; they fail with an
         * [IllegalArgumentException] for a variant other than those of [BubbleVariant].
         *
         * @since 1.0.0
         */
        public val Default: BubbleStyles = BubbleStyles(::defaultBubbleStyle)
    }
}

/**
 * Returns the style of a [Bubble] of a variant in the theme of the composition, with the overrides of its component
 * styles.
 *
 * @param variant the variant of the bubble.
 * @return the style of the bubble.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun bubbleStyle(variant: BubbleVariant): BubbleStyle = BubbleStyleKey.current.resolve(theme, variant)

internal fun defaultBubbleStyle(theme: Theme, variant: BubbleVariant): BubbleStyle {
    val paint = requireNotNull(paints[variant]) { "No default style for the bubble variant $variant." }(theme)
    val colors = theme.colors
    val isGhost = variant == BubbleVariant.Ghost
    val size = theme.typography.scale.sm
    return BubbleStyle(
        shape = RectangleShape.takeIf { isGhost } ?: RoundedCornerShape(theme.radii.xl),
        container = paint.container,
        content = paint.content,
        hover = paint.hover,
        border = colors.stroke.default.takeIf { variant == BubbleVariant.Outline } ?: Color.Transparent,
        focusBorder = colors.stroke.focus,
        ring = theme.ringColor(),
        ringWidth = theme.focusRing.width,
        padding = PaddingValues(0.dp).takeIf { isGhost } ?: filledPaddingOf(theme),
        textStyle = theme.textStyleOf(size = size, lineHeight = theme.typography.leading.relaxed),
        maxWidthFraction = 1f.takeIf { isGhost } ?: MAX_WIDTH,
        gap = theme.spacing(steps = 1f),
        groupGap = theme.spacing(steps = 2f),
        reactions = BubbleReactionsStyle(
            shape = CircleShape,
            container = colors.fill.soft,
            content = colors.content.strong,
            ring = colors.surface.raised,
            ringWidth = theme.focusRing.width,
            padding = PaddingValues(horizontal = theme.spacing(steps = 1.5f), vertical = theme.spacing(steps = 0.5f)),
            gap = theme.spacing(steps = 1f),
            inset = theme.spacing(steps = 3f),
            overlap = OVERLAP,
            textStyle = theme.textStyleOf(size = size),
        ),
    )
}

private fun Theme.tint(light: Double, dark: Double, chroma: Double): Color {
    val primary = colors.accent.solid.toOklch()
    val lightness = dark.takeIf { isDark } ?: light
    return primary.copy(lightness = lightness, chroma = primary.chroma * chroma).toColor()
}

/**
 * The key of the styles of a [Bubble] in the component styles of a theme.
 *
 * @since 1.0.0
 */
public val BubbleStyleKey: StyleKey<BubbleStyles> = StyleKey(name = "bubble") { _ -> BubbleStyles.Default }

private fun filledPaddingOf(theme: Theme): PaddingValues =
    PaddingValues(horizontal = theme.spacing(steps = 3f), vertical = theme.spacing(steps = 2f))
