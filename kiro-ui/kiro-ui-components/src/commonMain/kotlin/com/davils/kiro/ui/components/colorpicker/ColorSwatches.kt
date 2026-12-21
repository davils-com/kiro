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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor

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
    val requesters = remember(colors.size) { List(colors.size) { FocusRequester() } }
    var focused by remember { mutableIntStateOf(-1) }
    var pending by remember { mutableIntStateOf(-1) }
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Horizontal,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { List(colors.size) { enabled } },
        current = { focused.takeIf { index -> index >= 0 } ?: chosen },
        onTarget = { index ->
            pending = index
            onChoose(colors[index])
        },
    )
    LaunchedEffect(key1 = pending, key2 = chosen) {
        if (pending == chosen && chosen >= 0) {
            requesters[chosen].requestFocus()
            pending = -1
        }
    }
    FlowRow(
        modifier = Modifier.selectableGroup().then(keys),
        horizontalArrangement = Arrangement.spacedBy(style.swatchGap),
        verticalArrangement = Arrangement.spacedBy(style.swatchGap),
    ) {
        colors.forEachIndexed { index, color ->
            ColorSwatch(
                color = color,
                label = labelOf(color),
                isSelected = index == chosen,
                isTabbable = index == maxOf(a = chosen, b = 0),
                enabled = enabled,
                style = style,
                modifier = Modifier
                    .focusRequester(requesters[index])
                    .onFocusChanged { focus -> if (focus.isFocused) focused = index },
                onSelect = { onChoose(color) },
            )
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
    val source = remember { MutableInteractionSource() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val choosing = Modifier.selectable(
        selected = isSelected,
        interactionSource = source,
        indication = null,
        enabled = enabled,
        role = Role.RadioButton,
        onClick = onSelect,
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
                .focusProperties { canFocus = isTabbable && enabled }
                .pressableCursor(enabled = enabled)
                .focusAnchor()
                .then(choosing),
        ),
    )
}
