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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.darkAware
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlin.time.Duration.Companion.seconds

private const val DARK_FILL: Float = 0.3f
private const val SOFT: Float = 0.1f
private const val BORDER_LIGHT: Float = 0.3f
private const val BORDER_DARK: Float = 0.4f
private const val COPIED_SECONDS: Int = 2
private const val ROW_LIMIT: Int = 1_000
private const val ROW_LENGTH: Int = 10_000

private val known: Set<CodeBlockVariant> = setOf(CodeBlockVariant.Default, CodeBlockVariant.Destructive)
private val sizes: Set<CodeBlockSize> = setOf(CodeBlockSize.Default, CodeBlockSize.Sm)

/**
 * Resolves the [CodeBlockStyle] of a [CodeBlock] for a theme, a variant and a size.
 *
 * Register your own under [CodeBlockStyleKey] in the component styles of a theme to change every code block.
 *
 * @since 1.0.0
 */
public fun interface CodeBlockStyles {
    /**
     * Returns the style of a code block.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant of the code block.
     * @param size the size of the code block.
     * @return the style of a code block of [variant] and [size].
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: CodeBlockVariant, size: CodeBlockSize): CodeBlockStyle

    /**
     * Holds the default code block styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default code block styles, derived from the colors, radii, focus ring and typography of the theme for the
         * variants of [CodeBlockVariant] and the sizes of [CodeBlockSize].
         *
         * @since 1.0.0
         */
        public val Default: CodeBlockStyles = CodeBlockStyles(::defaultCodeBlockStyle)
    }
}

/**
 * Returns the code block style of the current theme for a variant and a size.
 *
 * @param variant the variant of the code block.
 * @param size the size of the code block.
 * @return the style that the [CodeBlockStyles] registered under [CodeBlockStyleKey] resolve for [variant] and [size].
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun codeBlockStyle(variant: CodeBlockVariant, size: CodeBlockSize): CodeBlockStyle =
    CodeBlockStyleKey.current.resolve(theme, variant, size)

private fun fillOf(theme: Theme): Color = theme.inputTint(DARK_FILL).takeIf { theme.isDark } ?: Color.Transparent

internal fun defaultCodeBlockStyle(theme: Theme, variant: CodeBlockVariant, size: CodeBlockSize): CodeBlockStyle {
    require(variant in known) { "No default style for the code block variant $variant." }
    require(size in sizes) { "No default style for the code block size $size." }
    val colors = theme.colors
    val isDestructive = variant == CodeBlockVariant.Destructive
    val isSmall = size == CodeBlockSize.Sm
    val scale = theme.typography.scale
    val text = scale.xs.takeIf { isSmall } ?: scale.sm
    val critical = colors.status.critical.content
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val destructiveBorder = critical.copy(alpha = theme.darkAware(light = BORDER_LIGHT, dark = BORDER_DARK))
    return CodeBlockStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        border = Border(
            width = theme.borders.thin,
            color = destructiveBorder.takeIf { isDestructive } ?: colors.stroke.field,
        ),
        focusBorder = colors.stroke.focus,
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        container = Color.Transparent.takeIf { isDestructive } ?: fillOf(theme),
        content = critical.takeIf { isDestructive } ?: colors.content.strong,
        muted = critical.takeIf { isDestructive } ?: colors.content.subtle,
        titleStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        codeStyle = theme.textStyleOf(
            size = text,
            lineHeight = theme.typography.leading.relaxed,
            family = theme.typography.families.mono,
        ),
        padding = theme.spacing(steps = 2.5f).takeIf { isSmall } ?: theme.spacing(steps = 3f),
        sectionGap = theme.spacing(steps = 1.5f).takeIf { isSmall } ?: theme.spacing(steps = 2f),
        gap = theme.spacing(steps = 2f),
        gutterMinWidth = theme.spacing(steps = 6f),
        gutterGap = theme.spacing(steps = 3f),
        titleGap = theme.spacing(steps = 1.5f),
        actionGap = theme.spacing(steps = 1f),
        markerInset = theme.spacing(steps = 1f),
        areActionsAlwaysShown = false,
        added = colors.fill.soft,
        removed = colors.status.critical.content
            .copy(alpha = SOFT),
        removedMarker = colors.status.critical.content,
        highlighted = colors.fill.soft,
        actionSurface = colors.surface.canvas,
        actionRing = Border(width = theme.borders.thin, color = colors.content.strong.copy(alpha = SOFT)),
        iconSize = theme.sizes.sm.icon,
        copyIcon = Lucide.Copy,
        copiedIcon = Lucide.Check,
        copyLabel = ComponentTexts.codeBlock.copy.text(theme.formats),
        copiedLabel = ComponentTexts.codeBlock.copied.text(theme.formats),
        copiedDuration = COPIED_SECONDS.seconds,
        rowLimit = ROW_LIMIT,
        rowLength = ROW_LENGTH,
        moreStyle = buttons.resolve(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.Sm),
        moreLabel = CodeBlockText(theme.formats)::more,
    )
}

/**
 * The key of the code block styles in the component styles of a theme, named `code-block`.
 *
 * @since 1.0.0
 */
public val CodeBlockStyleKey: StyleKey<CodeBlockStyles> = StyleKey(name = "code-block") { _ -> CodeBlockStyles.Default }
