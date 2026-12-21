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

package com.davils.kiro.ui.components.dialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.outlineColor
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.elevation.BoxShadow
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val RING_ALPHA: Float = 0.1f
private const val FOOTER_ALPHA: Float = 0.5f
private const val SCRIM_ALPHA: Float = 0.1f

/**
 * Resolves the [DialogStyle] of a [Dialog] for a theme.
 *
 * Register an implementation under [DialogStyleKey] in the components of a theme to change the style of every
 * dialog.
 *
 * @since 1.0.0
 */
public fun interface DialogStyles {
    /**
     * Returns the style of a dialog.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the dialog.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DialogStyle

    /**
     * Holds the default styles of a dialog.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a dialog, derived from the popover colors, the radii and the typography of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: DialogStyles = DialogStyles(::defaultDialogStyle)
    }
}

/**
 * Returns the style of a [Dialog], as the [DialogStyles] of the current theme resolve it.
 *
 * @return the style of the dialog.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dialogStyle(): DialogStyle = DialogStyleKey.current.resolve(theme)

internal fun defaultDialogStyle(theme: Theme): DialogStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    return DialogStyle(
        panel = PanelStyle(
            container = colors.surface.overlay,
            content = colors.content.strong,
            shape = RoundedCornerShape(theme.radii.xl),
            ring = Border(width = theme.borders.thin, color = theme.outlineColor(RING_ALPHA)),
            shadow = BoxShadow.None,
            padding = theme.spacing(steps = 4f),
        ),
        radius = theme.radii.xl,
        maxWidth = theme.spacing(steps = 96f),
        margin = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 4f),
        textStyle = theme.textStyleOf(size = scale.sm),
        headerGap = theme.spacing(steps = 2f),
        titleStyle = theme.textStyleOf(
            size = scale.base,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.none,
            family = theme.typography.families.heading,
        ),
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        descriptionColor = colors.content.subtle,
        footerContainer = colors.fill.soft.copy(alpha = FOOTER_ALPHA),
        footerBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        footerGap = theme.spacing(steps = 2f),
        closeIcon = Lucide.X,
        closeOffset = theme.spacing(steps = 2f),
        closeLabel = ComponentTexts.dialog.close.text(theme.formats),
        scrim = colors.scrim.copy(alpha = SCRIM_ALPHA),
    )
}

/**
 * The key of the [DialogStyles] of a [Dialog] in the components of a theme; its default is [DialogStyles.Default].
 *
 * @since 1.0.0
 */
public val DialogStyleKey: StyleKey<DialogStyles> = StyleKey(name = "dialog") { _ -> DialogStyles.Default }
