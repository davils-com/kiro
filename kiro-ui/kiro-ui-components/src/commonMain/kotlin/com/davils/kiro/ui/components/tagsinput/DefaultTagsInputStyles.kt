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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.fieldColorsOf
import com.davils.kiro.ui.components.input.inputTextStyleOf
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val PADDING_STEPS: Float = 1f
private const val INPUT_PADDING_STEPS: Float = 1.5f
private const val INPUT_WIDTH_STEPS: Float = 20f

internal fun defaultTagsInputStyle(theme: Theme): TagsInputStyle {
    val control = theme.sizes.md
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val texts = TagTexts(theme.formats)
    return TagsInputStyle(
        height = control.height,
        shape = theme.radii.shape(theme.radii.lg),
        colors = fieldColorsOf(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        horizontalPadding = theme.spacing(PADDING_STEPS),
        verticalPadding = theme.spacing(PADDING_STEPS),
        gap = theme.spacing(PADDING_STEPS),
        text = inputTextStyleOf(theme),
        inputPadding = theme.spacing(INPUT_PADDING_STEPS),
        inputMinWidth = theme.spacing(INPUT_WIDTH_STEPS),
        tag = tagStyleOf(theme = theme, texts = texts),
        clearButton = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        clearIcon = Lucide.X,
        clearLabel = ComponentTexts.tagsInput.clear.text(theme.formats),
        added = texts::added,
        removed = texts::removed,
        refused = texts::refused,
        cleared = ComponentTexts.tagsInput.cleared.text(theme.formats),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun tagStyleOf(theme: Theme, texts: TagTexts): TagsInputTagStyle {
    val colors = theme.colors
    val control = theme.sizes.xs
    return TagsInputTagStyle(
        height = control.height,
        startPadding = control.padding,
        shape = theme.radii.shape(theme.radii.sm),
        textStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        container = colors.fill.soft,
        content = colors.content.strong,
        border = Border(width = theme.borders.thin, color = Color.Transparent),
        highlightContainer = colors.accent.solid,
        highlightContent = colors.accent.onSolid,
        highlightBorder = Border(width = theme.borders.thin, color = colors.accent.solid),
        removeIcon = Lucide.X,
        removeIconSize = control.icon,
        removeColor = StateValue(default = colors.content.subtle, hovered = colors.content.strong),
        removeLabel = texts::remove,
    )
}
