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

package com.davils.kiro.ui.components.datepicker

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.field.isWrongInField
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun PickerFrame(
    text: String?,
    placeholder: String,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier,
    state: PickerState,
    style: DatePickerStyle,
    calendar: @Composable ColumnScope.() -> Unit,
) {
    val shown = text ?: placeholder
    val sized = modifier.width(style.triggerWidth.scaledWithText())
    val named = sized
        .fieldControl(value = shown, isInvalid = state.isInvalid)
        .expandable(isExpanded = isOpen, enabled = state.isEnabled, onExpandedChange = onOpenChange)
    Popover(
        expanded = isOpen,
        onExpandedChange = onOpenChange,
        trigger = {
            Button(
                onClick = { onOpenChange(!isOpen) },
                modifier = named,
                variant = ButtonVariant.Outline,
                enabled = state.isEnabled,
                style = triggerOf(isWrong = isWrongInField(state.isInvalid), style = style),
            ) {
                Icon(icon = style.icon, placement = IconPlacement.Leading)
                Text(
                    text = shown,
                    color = style.placeholderColor.takeIf { text == null } ?: style.trigger.colors.content.default,
                    maxLines = 1.linesScaledWithText(),
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        },
        placement = Placement(align = Align.Center),
        style = style.popover,
        content = calendar,
    )
}

private fun triggerOf(isWrong: Boolean, style: DatePickerStyle): ButtonStyle {
    if (!isWrong) return style.trigger
    val colors = style.trigger.colors.copy(
        border = StateValue(default = style.invalidBorder),
        ring = StateValue(default = style.invalidRing),
    )
    return style.trigger.copy(colors = colors)
}
