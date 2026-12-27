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

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.roving.RovingFocusEffect
import com.davils.kiro.ui.components.primitive.roving.rememberRovingFocus
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColorSwatches(
    colors: List<Color>,
    chosen: Int,
    onChoose: (Color) -> Unit,
    labelOf: (Color) -> String,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    val available = List(colors.size) { enabled }
    val stop = rovingStop(preferred = chosen, isEnabled = available)
    val roving = rememberRovingFocus(colors)
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Horizontal,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { available },
        current = { roving.focused.takeIf { index -> index >= 0 } ?: stop },
        onTarget = { index ->
            roving.ask(index)
            onChoose(colors[index])
        },
    )
    RovingFocusEffect(roving = roving, stop = chosen)
    FlowRow(
        modifier = Modifier.selectableGroup().then(keys),
        horizontalArrangement = Arrangement.spacedBy(style.swatchGap),
        verticalArrangement = Arrangement.spacedBy(style.swatchGap),
    ) {
        colors.forEachIndexed { index, color ->
            key(roving.keys[index]) {
                ColorSwatch(
                    color = color,
                    label = labelOf(color),
                    isSelected = index == chosen,
                    isTabbable = index == stop,
                    enabled = enabled,
                    style = style,
                    modifier = roving.item(index),
                    onSelect = { onChoose(color) },
                )
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    label: String,
    isSelected: Boolean,
    isTabbable: Boolean,
    enabled: Boolean,
    style: ColorPickerStyle,
    modifier: Modifier,
    onSelect: () -> Unit,
) {
    val gate = rememberFocusGate()
    val source = remember { MutableInteractionSource() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val choosing = Modifier.selectable(
        selected = isSelected,
        interactionSource = source,
        indication = null,
        enabled = enabled,
        role = Role.RadioButton,
        onClick = gate.first(onSelect),
    )
    val frame = Modifier.surface(
        shape = style.swatchShape,
        color = Color.Transparent,
        border = style.selectedBorder.takeIf { isSelected } ?: style.swatchBorder,
        ring = style.ring.takeIf { isFocusVisible },
    )
    Box(
        modifier = modifier.then(
            Modifier
                .size(style.swatchSize)
                .semantics { contentDescription = label }
                .colorFill(color = color, shape = style.swatchShape, style = style)
                .then(frame)
                .then(gate.item(isTabbable && enabled))
                .pressableCursor(enabled = enabled)
                .focusAnchor()
                .then(choosing),
        ),
    )
}
