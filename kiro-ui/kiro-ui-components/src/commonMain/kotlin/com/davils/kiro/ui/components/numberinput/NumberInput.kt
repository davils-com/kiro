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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonStyleKey
import com.davils.kiro.ui.components.inputgroup.InputGroupStyleKey
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus

private const val LARGE_STEPS: Int = 10

/**
 * A field for one number, with buttons that lower and raise it by a step.
 *
 * What is typed is taken when the field loses the focus or Enter is pressed: it is brought into the range of [scale]
 * and onto a step, and a text that is no number empties the field. The arrow keys up and down change the number by one
 * step, Page Up and Page Down by the large step of the style. A button rests when the number cannot go further. The
 * icons, the labels and the look of the buttons come from the style.
 *
 * @param value the number, or `null` while the field is empty.
 * @param onValueChange called with the new number, or `null` when the field was emptied.
 * @param modifier the modifier of the field.
 * @param scale the range of the numbers the field takes and the step between them.
 * @param placeholder the text shown while the field is empty, or `null` for none.
 * @param enabled whether the number can be changed.
 * @param isInvalid whether the field shows the invalid state.
 * @param style the look, the texts and the number format of the field.
 * @since 1.0.0
 */
@Composable
public fun NumberInput(
    value: Double?,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier,
    scale: NumberScale = NumberScale(),
    placeholder: String? = null,
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    style: NumberInputStyle = numberInputStyle(),
) {
    var typed by remember { mutableStateOf<String?>(null) }
    val current = typed?.let(style.parse) ?: value.takeIf { typed == null }
    val commit = {
        val parsed = typed?.let(style.parse)
        if (typed != null) onValueChange(parsed?.let(scale::settled))
        typed = null
    }
    val move = { count: Int ->
        typed = null
        onValueChange(scale.stepped(value = current, count = count))
    }
    val keys = Modifier.onPreviewKeyEvent { event ->
        val action = keyAction(key = event.key, largeSteps = style.largeSteps, move = move, commit = commit)
            ?.takeIf { enabled && event.type == KeyEventType.KeyDown }
        action?.invoke()
        action != null && event.key != Key.Enter
    }
    val settling = Modifier.onFocusChanged { focus -> if (!focus.hasFocus) commit() }
    val options = InputOptions(keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
    InputGroup(
        modifier = modifier.then(settling).then(keys),
        enabled = enabled,
        isInvalid = isInvalid,
        style = style.group,
    ) {
        input(
            value = typed ?: value?.let(style.format).orEmpty(),
            onValueChange = { text -> typed = text },
            placeholder = placeholder,
            options = options,
        )
        addon(align = InputGroupAlign.InlineEnd) {
            NumberInputStep(
                onClick = { move(-1) },
                icon = style.decrementIcon,
                label = style.decrementLabel,
                enabled = enabled && scale.canStep(value = current, count = -1),
                style = style.button,
            )
            NumberInputStep(
                onClick = { move(1) },
                icon = style.incrementIcon,
                label = style.incrementLabel,
                enabled = enabled && scale.canStep(value = current, count = 1),
                style = style.button,
            )
        }
    }
}

/**
 * A button of a [NumberInput] that changes the number by a step.
 *
 * @param onClick called when the button is pressed.
 * @param icon the icon of the button.
 * @param label the spoken label of the button.
 * @param modifier the modifier of the button.
 * @param enabled whether the button can be pressed.
 * @param style the look of the button.
 * @since 1.0.0
 */
@Composable
public fun NumberInputStep(
    onClick: () -> Unit,
    icon: IconGraphic,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: ButtonStyle = numberInputStyle().button,
) {
    InputGroupButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label },
        size = InputGroupButtonSize.IconXs,
        enabled = enabled,
        style = style,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

private fun keyAction(key: Key, largeSteps: Int, move: (Int) -> Unit, commit: () -> Unit): (() -> Unit)? {
    val actions: Map<Key, () -> Unit> = mapOf(
        Key.DirectionUp to { move(1) },
        Key.DirectionDown to { move(-1) },
        Key.PageUp to { move(largeSteps) },
        Key.PageDown to { move(-largeSteps) },
        Key.Enter to commit,
    )
    return actions[key]
}

internal fun defaultNumberInputStyle(theme: Theme): NumberInputStyle {
    val groups = theme.components.resolve(InputGroupStyleKey, theme)
    val buttons = theme.components.resolve(InputGroupButtonStyleKey, theme)
    val text = NumberText(theme.formats)
    return NumberInputStyle(
        group = groups.resolve(theme),
        button = buttons.resolve(theme, ButtonVariant.Ghost, InputGroupButtonSize.IconXs),
        decrementIcon = Lucide.Minus,
        incrementIcon = Lucide.Plus,
        decrementLabel = ComponentTexts.numberInput.decrement.text(theme.formats),
        incrementLabel = ComponentTexts.numberInput.increment.text(theme.formats),
        largeSteps = LARGE_STEPS,
        format = text::format,
        parse = text::parse,
    )
}
