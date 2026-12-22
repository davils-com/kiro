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

package com.davils.kiro.ui.components.attachment

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf

private const val ERROR_BORDER: Float = 0.3f
private const val ERROR_MEDIA: Float = 0.1f
private const val PENDING: Float = 0.6f

private val known: Set<AttachmentSize> = setOf(
    AttachmentSize.Default,
    AttachmentSize.Sm,
    AttachmentSize.Xs,
)

/**
 * Resolves the [AttachmentStyle] of an [Attachment] for a theme and a size.
 *
 * Register your own under [AttachmentStyleKey] in the component styles of a theme to change every attachment.
 *
 * @since 1.0.0
 */
public fun interface AttachmentStyles {
    /**
     * Returns the style of an attachment.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the attachment.
     * @return the style of an attachment of [size].
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: AttachmentSize): AttachmentStyle

    /**
     * Holds the default attachment styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default attachment styles, derived from the colors, radii and typography of the theme for the sizes of
         * [AttachmentSize].
         *
         * @since 1.0.0
         */
        public val Default: AttachmentStyles = AttachmentStyles(::defaultAttachmentStyle)
    }
}

/**
 * Returns the attachment style of the current theme for a size.
 *
 * @param size the size of the attachment.
 * @return the style that the [AttachmentStyles] registered under [AttachmentStyleKey] resolve for [size].
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun attachmentStyle(size: AttachmentSize): AttachmentStyle = AttachmentStyleKey.current.resolve(
    theme,
    size,
)

internal fun defaultAttachmentStyle(theme: Theme, size: AttachmentSize): AttachmentStyle {
    require(size in known) { "No default style for the attachment size $size." }
    val colors = theme.colors
    val scale = theme.typography.scale
    val isXs = size == AttachmentSize.Xs
    val text = scale.sm.takeIf { size == AttachmentSize.Default } ?: scale.xs
    val inset = theme.spacing(steps = size.pick(xs = 1f, sm = 1.5f, default = 2f))
    return AttachmentStyle(
        shape = RoundedCornerShape(theme.radii.lg.takeIf { isXs } ?: theme.radii.xl),
        container = colors.surface.raised,
        content = colors.content.strong,
        border = colors.stroke.default,
        errorBorder = colors.status.critical.content
            .copy(alpha = ERROR_BORDER),
        hover = colors.fill.faint,
        ring = theme.ringColor(),
        gap = theme.spacing(steps = size.pick(xs = 1.5f, sm = 2.5f, default = 2f)),
        contentPadding = theme.spacing(steps = size.pick(xs = 1.5f, sm = 2f, default = 2.5f)),
        contentVerticalPadding = inset,
        mediaPadding = inset,
        minWidth = theme.spacing(steps = 40f),
        verticalWidth = theme.spacing(steps = 24f),
        verticalContentWidth = theme.spacing(steps = 30f),
        mediaSize = theme.spacing(steps = size.pick(xs = 7f, sm = 8f, default = 10f)),
        mediaShape = RoundedCornerShape(theme.radii.md.takeIf { isXs } ?: theme.radii.lg),
        mediaContainer = colors.fill.soft,
        errorMedia = colors.status.critical.content
            .copy(alpha = ERROR_MEDIA),
        errorContent = theme.tintedDestructive(),
        iconSize = theme.spacing(steps = size.pick(xs = 3.5f, sm = 4f, default = 4f)),
        textStyle = theme.textStyleOf(size = text, lineHeight = theme.typography.leading.tight),
        titleStyle = theme.textStyleOf(
            size = text,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.tight,
        ),
        descriptionStyle = theme.textStyleOf(size = scale.xs),
        descriptionColor = colors.content.subtle,
        pendingAlpha = PENDING,
        actionInset = theme.spacing(steps = 3f),
        groupGap = theme.spacing(steps = 3f),
        dash = theme.spacing(steps = 1f).value,
        borderWidth = theme.borders.thin,
        verticalIconSize = theme.spacing(steps = 6f),
        verticalContentInset = theme.spacing(steps = 1f),
        descriptionGap = theme.spacing(steps = 0.5f),
        actionGap = theme.spacing(steps = 1f),
        groupPadding = theme.spacing(steps = 1f),
    )
}

private fun AttachmentSize.pick(xs: Float, sm: Float, default: Float): Float {
    if (this == AttachmentSize.Xs) return xs
    return sm.takeIf { this == AttachmentSize.Sm } ?: default
}

internal fun AttachmentStyle.errorDescription(): Color = errorContent

/**
 * The key of the attachment styles in the component styles of a theme, named `attachment`.
 *
 * @since 1.0.0
 */
public val AttachmentStyleKey: StyleKey<AttachmentStyles> = StyleKey(
    name = "attachment",
) { _ -> AttachmentStyles.Default }
