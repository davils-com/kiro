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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Upload
import kotlin.time.Duration.Companion.seconds

private const val HALF: Float = 0.5f

private const val TINT: Float = 0.1f

/**
 * Resolves the [DropZoneStyle] of a theme.
 *
 * The styles of a theme are found under [DropZoneStyleKey]. Override them in [Theme.components] to change every drop
 * zone of the theme.
 *
 * @since 1.0.0
 */
public fun interface DropZoneStyles {
    /**
     * Returns the style of a drop zone for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a drop zone.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DropZoneStyle

    /**
     * Holds the default [DropZoneStyles].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default drop zone styles, which derive the style from the tokens of the theme alone.
         *
         * @since 1.0.0
         */
        public val Default: DropZoneStyles = DropZoneStyles(::defaultDropZoneStyle)
    }
}

/**
 * Returns the style of a drop zone in the current theme: the [DropZoneStyles] under [DropZoneStyleKey], changed by
 * the overrides of [Theme.components]. It is the default style of [DropZone].
 *
 * @return the style of a drop zone in the current theme.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dropZoneStyle(): DropZoneStyle = DropZoneStyleKey.current.resolve(theme)

/**
 * The key of the drop zone styles in [Theme.components]. Its default is [DropZoneStyles.Default].
 *
 * @since 1.0.0
 */
public val DropZoneStyleKey: StyleKey<DropZoneStyles> = StyleKey(name = "dropZone") { _ -> DropZoneStyles.Default }

private fun defaultDropZoneStyle(theme: Theme): DropZoneStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = ComponentTexts.dropZone
    val formats = theme.formats
    val idle = DropZoneColors(
        container = Color.Transparent,
        border = colors.stroke.field,
        content = colors.content.strong,
        icon = colors.content.subtle,
    )
    val title = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium)
    val description = theme.textStyleOf(size = scale.sm)
    return DropZoneStyle(
        shape = RoundedCornerShape(theme.radii.xl),
        idle = idle,
        hovered = idle.copy(container = colors.fill.soft),
        active = idle.copy(border = colors.accent.solid.copy(alpha = HALF)),
        over = idle.copy(
            container = colors.accent.solid.copy(alpha = TINT),
            border = colors.accent.solid,
            icon = colors.accent.solid,
        ),
        refused = DropZoneColors(
            container = colors.status.critical.content
                .copy(alpha = TINT),
            border = colors.status.critical.content,
            content = theme.tintedDestructive(),
            icon = theme.tintedDestructive(),
        ),
        colorAnimation = theme.colorTransition(),
        outlineWidth = theme.borders.thin,
        dash = theme.spacing(steps = 1f),
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        minHeight = theme.spacing(steps = 40f),
        padding = theme.spacing(steps = 6f),
        gap = theme.spacing(steps = 2f),
        idleIcon = Lucide.Upload,
        refusedIcon = Lucide.CircleX,
        iconSize = theme.spacing(steps = 6f),
        titleStyle = title.copy(textAlign = TextAlign.Center),
        descriptionStyle = description.copy(textAlign = TextAlign.Center),
        descriptionColor = colors.content.subtle,
        disabledAlpha = theme.disabledAlpha,
        refusedDuration = 3.seconds,
        title = texts.title.text(formats),
        overTitle = texts.over.text(formats),
        refusedTitle = texts.refused.text(formats),
        description = texts.description.text(formats),
        browseDescription = texts.browse.text(formats),
        pasteLabel = texts.paste.text(formats),
    )
}
