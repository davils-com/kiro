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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.KeyboardType
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.interaction.isSubmit
import com.davils.kiro.ui.components.primitive.textfield.BoundDraft
import com.davils.kiro.ui.components.text.Text

private val steps: Map<Key, Int> = mapOf(Key.DirectionUp to 1, Key.DirectionDown to -1)

@Composable
internal fun ColorChannelFields(
    channels: List<ColorChannel>,
    color: HsvColor,
    onChange: (HsvColor) -> Unit,
    onCommit: () -> Unit,
    named: (String) -> String,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(style.gap), verticalAlignment = Alignment.Bottom) {
        channels.forEach { channel ->
            val label = style.channelLabel(channel)
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(style.channelGap),
            ) {
                Text(
                    text = label,
                    modifier = Modifier.clearAndSetSemantics {},
                    style = style.channelLabelStyle,
                    color = style.channelLabelColor,
                )
                NamedControl(name = named(label)) {
                    ColorChannelField(
                        number = color.numberOf(channel),
                        highest = channel.highest,
                        onChange = { number -> onChange(color.with(channel = channel, number = number)) },
                        onCommit = onCommit,
                        enabled = enabled,
                        style = style,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorChannelField(
    number: Int,
    highest: Int,
    onChange: (Int) -> Unit,
    onCommit: () -> Unit,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    val draft = remember { BoundDraft<Int>() }
    draft.bind(value = number, isEnabled = enabled)
    val typed = draft.text
    val taken = { text: String ->
        val entered = text.trim().toIntOrNull()
        entered?.takeIf { count -> count in 0..highest }
    }
    val settle = {
        if (draft.text != null) onCommit()
        draft.drop()
    }
    val step = { count: Int ->
        draft.drop()
        onChange((number + count).coerceIn(minimumValue = 0, maximumValue = highest))
        onCommit()
    }
    val keys = Modifier.onPreviewKeyEvent { event ->
        val isPressed = enabled && event.type == KeyEventType.KeyDown && !event.isChord
        val count = steps[event.key]?.takeIf { isPressed }
        val size = style.largeSteps.takeIf { event.isShiftPressed } ?: 1
        count?.let { direction -> step(direction * size) }
        if (enabled && event.isSubmit) settle()
        count != null
    }
    val settling = Modifier.onFocusChanged { focus -> if (!focus.hasFocus) settle() }
    Input(
        value = typed ?: "$number",
        onValueChange = { entered ->
            draft.type(entered)
            taken(entered)?.let { count ->
                draft.expect(count)
                onChange(count)
            }
        },
        modifier = settling.then(keys),
        enabled = enabled,
        isInvalid = typed?.let { entered -> taken(entered) == null } == true,
        options = InputOptions(keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)),
        style = style.input,
    )
}
