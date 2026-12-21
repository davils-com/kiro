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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions

@Composable
internal fun ColorHexField(
    color: Color,
    onChange: (Color) -> Unit,
    onCommit: () -> Unit,
    text: HexColorText,
    enabled: Boolean,
    style: ColorPickerStyle,
    modifier: Modifier,
) {
    var typed by remember { mutableStateOf<String?>(null) }
    val settle = {
        val parsed = typed?.let { entered -> text.parse(entered) }
        parsed?.let(onChange)
        if (typed != null) onCommit()
        typed = null
    }
    val keys = Modifier.onPreviewKeyEvent { event ->
        val isEnter = event.key == Key.Enter && event.type == KeyEventType.KeyDown
        if (isEnter && enabled) settle()
        false
    }
    val settling = Modifier.onFocusChanged { focus -> if (!focus.hasFocus) settle() }
    val keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)
    Input(
        value = typed ?: text.format(color),
        onValueChange = { entered ->
            typed = entered
            text.parse(text = entered, isShortAllowed = false)?.let(onChange)
        },
        modifier = modifier.then(settling).then(keys),
        enabled = enabled,
        options = InputOptions(keyboardOptions = keyboard),
        style = style.input,
    )
}
