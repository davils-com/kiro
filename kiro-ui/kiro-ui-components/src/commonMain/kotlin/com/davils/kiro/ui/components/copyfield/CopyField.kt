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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.input.fieldColorsOf
import com.davils.kiro.ui.components.input.inputTextStyleOf
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.FieldText
import com.davils.kiro.ui.components.primitive.textfield.TextFieldCore
import com.davils.kiro.ui.components.primitive.textfield.collectFieldState
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlin.time.Duration

private const val END_STEPS: Float = 1f

/**
 * A field that shows a value which cannot be edited, with a button that copies it to the clipboard.
 *
 * Use it for a value that people take elsewhere, such as a key, a link or a command. The value can be selected and
 * scrolled like a text, and the button says whether the clipboard took it. The field is named by the label of the
 * field around it, or by [label] without one.
 *
 * @param value the value that is shown and copied.
 * @param modifier the modifier of the field.
 * @param label the text shown in front of the value, which names the field without a label around it, or `null` for
 * none.
 * @param enabled whether the value can be selected and copied.
 * @param style the look of the field and of its copy button.
 * @param secretDuration how long the clipboard keeps the text of a secret, which is also marked so that clipboard
 * managers leave it out, or `null` for a text that is no secret.
 * @since 1.0.0
 */
@Composable
public fun CopyField(
    value: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    style: CopyFieldStyle = copyFieldStyle(),
    secretDuration: Duration? = null,
) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectFieldState(isDisabled = !enabled, isInvalid = false)
    val colors = style.colors.animate(state = state, animation = style.colorAnimation)
    val alpha = disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha)
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    Row(
        modifier = modifier.then(
            Modifier
                .graphicsLayer { this.alpha = alpha }
                .semantics { if (!enabled) disabled() }
                .fillMaxWidth()
                .heightIn(min = style.height.scaledWithText())
                .then(surface)
                .hoverable(interactionSource = source, enabled = enabled)
                .padding(start = style.startPadding, end = style.endPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        label?.let { text ->
            Text(text = text, style = style.labelStyle, color = style.labelColor, maxLines = 1.linesScaledWithText())
        }
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            TextFieldCore(
                text = FieldText(value = value, onValueChange = {}, placeholder = null),
                modifier = Modifier.weight(1f).fieldControl(fallback = label),
                enabled = enabled,
                options = InputOptions(isReadOnly = true),
                isSingleLine = true,
                padding = PaddingValues(),
                style = style.text,
                interactionSource = source,
            )
        }
        CopyButton(value = value, enabled = enabled, style = style.button, secretDuration = secretDuration)
    }
}

internal fun defaultCopyFieldStyle(theme: Theme): CopyFieldStyle {
    val control = theme.sizes.md
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val copies = theme.components.resolve(CopyButtonStyleKey, theme)
    val button = copies.resolve(theme)
    return CopyFieldStyle(
        height = control.height,
        shape = theme.radii.shape(theme.radii.lg),
        colors = fieldColorsOf(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        startPadding = control.padding,
        endPadding = theme.spacing(END_STEPS),
        gap = control.gap,
        text = inputTextStyleOf(theme),
        labelStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        labelColor = theme.colors.content.subtle,
        button = button.copy(button = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs)),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
