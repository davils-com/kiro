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

package com.davils.kiro.ui.components.editable

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.fieldColorsOf
import com.davils.kiro.ui.components.input.inputTextStyleOf
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSize
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.X

private const val PADDING_STEPS: Float = 2f

private val controls: Map<EditableSize, (Theme) -> ControlSize> = mapOf(
    EditableSize.Default to { theme -> theme.sizes.md },
    EditableSize.Sm to { theme -> theme.sizes.sm },
    EditableSize.Lg to { theme -> theme.sizes.lg },
)

private val texts: Map<EditableSize, (Theme) -> TextSize> = mapOf(
    EditableSize.Default to { theme -> theme.typography.scale.sm },
    EditableSize.Sm to { theme -> theme.typography.scale.xs },
    EditableSize.Lg to { theme -> theme.typography.scale.lg },
)

private val buttons: Map<EditableSize, ButtonSize> = mapOf(
    EditableSize.Default to ButtonSize.IconSm,
    EditableSize.Sm to ButtonSize.IconXs,
    EditableSize.Lg to ButtonSize.Icon,
)

internal fun defaultEditableStyle(theme: Theme, size: EditableSize): EditableStyle {
    val control = requireNotNull(controls[size]) { "No default style for the editable size $size." }
    val text = texts.getValue(size)
    val button = theme.components.resolve(ButtonStyleKey, theme)
    val colors = theme.colors
    val shown = theme.controlColors(
        container = StateValue(default = Color.Transparent, hovered = colors.fill.hover, pressed = colors.fill.pressed),
        content = StateValue(default = colors.content.strong),
    )
    return EditableStyle(
        height = control(theme).height,
        horizontalPadding = theme.spacing(PADDING_STEPS),
        gap = control(theme).gap,
        shape = theme.radii.shape(theme.radii.md),
        colors = shown,
        editColors = fieldColorsOf(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        text = inputTextStyleOf(theme).copy(textStyle = theme.textStyleOf(size = text(theme))),
        button = button.resolve(theme, ButtonVariant.Ghost, buttons.getValue(size)),
        editIcon = Lucide.Pencil,
        submitIcon = Lucide.Check,
        cancelIcon = Lucide.X,
        editLabel = ComponentTexts.editable.edit.text(theme.formats),
        submitLabel = ComponentTexts.editable.submit.text(theme.formats),
        cancelLabel = ComponentTexts.editable.cancel.text(theme.formats),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
