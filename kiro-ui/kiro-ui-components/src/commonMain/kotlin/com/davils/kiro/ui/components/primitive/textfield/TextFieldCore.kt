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

package com.davils.kiro.ui.components.primitive.textfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.inputText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.input.InputTextStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.textInput

private const val BULLET: String = "\u2022"

private val secureKeyboard: KeyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Password,
    autoCorrectEnabled = false,
)

@Composable
internal fun TextFieldCore(
    text: FieldText,
    modifier: Modifier,
    enabled: Boolean,
    options: InputOptions,
    isSingleLine: Boolean,
    padding: PaddingValues,
    style: InputTextStyle,
    interactionSource: MutableInteractionSource,
) {
    val textStyle = style.textStyle.copy(color = LocalContentColor.current)
    val alignment = alignmentOf(isSingleLine)
    val field = rememberValueField(value = text.value, onValueChange = text.onValueChange)
    val cursor = SolidColor(style.cursorColor)
    val typed = modifier.textInput(field.state).focusAnchor()
    val decorator = TextFieldDecorator { innerTextField ->
        Box(modifier = Modifier.padding(padding), contentAlignment = alignment) {
            text.placeholder?.takeIf { text.value.isEmpty() }?.let { placeholder ->
                Text(
                    text = placeholder,
                    style = textStyle,
                    color = style.placeholderColor,
                    maxLines = placeholderLinesOf(isSingleLine),
                    overflow = TextOverflow.Ellipsis,
                )
            }
            innerTextField()
        }
    }
    CompositionLocalProvider(LocalTextSelectionColors provides style.selectionColors) {
        when (options.isSecure) {
            true -> {
                BasicSecureTextField(
                    state = field.state,
                    modifier = typed.concealing(text.value),
                    enabled = enabled,
                    readOnly = options.isReadOnly,
                    inputTransformation = field,
                    textStyle = textStyle,
                    keyboardOptions = secureKeyboard.merge(options.keyboardOptions),
                    interactionSource = interactionSource,
                    cursorBrush = cursor,
                    decorator = decorator,
                    textObfuscationMode = TextObfuscationMode.Hidden,
                )
            }

            false -> {
                BasicTextField(
                    state = field.state,
                    modifier = typed,
                    enabled = enabled,
                    readOnly = options.isReadOnly,
                    inputTransformation = field,
                    textStyle = textStyle,
                    keyboardOptions = options.keyboardOptions,
                    lineLimits = lineLimitsOf(isSingleLine),
                    interactionSource = interactionSource,
                    cursorBrush = cursor,
                    decorator = decorator,
                )
            }
        }
    }
}

private fun Modifier.concealing(value: String): Modifier = semantics {
    val concealed = AnnotatedString(BULLET.repeat(value.length))
    editableText = concealed
    inputText = concealed
}

private fun alignmentOf(isSingleLine: Boolean): Alignment {
    if (isSingleLine) return Alignment.CenterStart
    return Alignment.TopStart
}

private fun placeholderLinesOf(isSingleLine: Boolean): Int {
    if (isSingleLine) return 1
    return Int.MAX_VALUE
}

private fun lineLimitsOf(isSingleLine: Boolean): TextFieldLineLimits {
    if (isSingleLine) return TextFieldLineLimits.SingleLine
    return TextFieldLineLimits.MultiLine()
}
