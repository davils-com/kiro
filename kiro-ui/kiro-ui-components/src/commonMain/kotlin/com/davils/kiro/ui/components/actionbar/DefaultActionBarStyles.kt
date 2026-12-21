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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.motion.tweenOf
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val HEIGHT_STEPS: Float = 2f
private const val PADDING_STEPS: Float = 2f
private const val GAP_STEPS: Float = 1f
private const val SELECTION_STEPS: Float = 2f
private const val SEPARATOR_STEPS: Float = 5f

internal fun defaultActionBarStyle(theme: Theme): ActionBarStyle {
    val colors = theme.colors
    val overlay = theme.motion.overlay
    val easings = theme.motion.easings
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val text = theme.typography.scale.sm
    return ActionBarStyle(
        height = theme.sizes.lg.height + theme.spacing(steps = HEIGHT_STEPS),
        padding = theme.spacing(steps = PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        shape = theme.radii.shape(theme.radii.xl),
        containerColor = colors.surface.overlay,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        shadow = theme.shadows.md,
        contentColor = colors.content.default,
        textStyle = theme.textStyleOf(size = text),
        selectionColor = colors.content.strong,
        selectionTextStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        selectionPadding = theme.spacing(steps = SELECTION_STEPS),
        separatorColor = colors.stroke.default,
        separatorThickness = theme.borders.thin,
        separatorHeight = theme.spacing(steps = SEPARATOR_STEPS),
        closeIcon = Lucide.X,
        closeLabel = ComponentTexts.actionBar.close.text(theme.formats),
        close = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        label = ComponentTexts.actionBar.label.text(theme.formats),
        selection = SelectionText(theme.formats)::of,
        slideDistance = overlay.slideDistance,
        enterAnimation = theme.tweenOf(duration = overlay.enterDuration, easing = easings.outExpo),
        exitAnimation = theme.tweenOf(duration = overlay.exitDuration, easing = easings.exit),
    )
}
