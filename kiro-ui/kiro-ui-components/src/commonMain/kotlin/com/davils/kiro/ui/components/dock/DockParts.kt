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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

/**
 * The dot below an active item of a [Dock].
 *
 * @param modifier the modifier of the dot.
 * @param style the style that gives the size and the color of the dot.
 * @since 1.0.0
 */
@Composable
public fun DockIndicator(modifier: Modifier = Modifier, style: DockStyle = dockStyle()) {
    Box(modifier = modifier.size(style.indicatorSize).background(color = style.indicatorColor, shape = CircleShape))
}

@Composable
internal fun DockItem(
    entry: DockEntry,
    scale: Float,
    isTabbable: Boolean,
    style: DockStyle,
    modifier: Modifier,
    indicator: @Composable () -> Unit,
) {
    val grown by animateFloatAsState(targetValue = scale, animationSpec = style.sizeAnimation)
    Tooltip(
        tooltip = { Text(text = entry.label) },
        placement = Placement(side = Side.Top, sideOffset = style.labelOffset),
        style = style.label,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            DockButton(entry = entry, scale = grown, isTabbable = isTabbable, style = style, modifier = modifier)
            Box(
                modifier = Modifier.padding(top = style.indicatorGap).size(style.indicatorSize),
                contentAlignment = Alignment.Center,
            ) {
                if (entry.isActive) indicator()
            }
        }
    }
}

@Composable
internal fun DockSeparator(style: DockStyle) {
    val item = style.itemSize.scaledWithText()
    Box(modifier = Modifier.height(item + style.indicatorGap + style.indicatorSize)) {
        Box(modifier = Modifier.width(style.separatorThickness).height(item).background(style.separatorColor))
    }
}

@Composable
private fun DockButton(entry: DockEntry, scale: Float, isTabbable: Boolean, style: DockStyle, modifier: Modifier) {
    val gate = rememberFocusGate()
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isDisabled = !entry.isEnabled)
    val fill by animateColor(targetValue = style.itemColors.resolve(state), animationSpec = style.colorAnimation)
    val pressing = Modifier.clickable(
        interactionSource = source,
        indication = null,
        enabled = entry.isEnabled,
        role = Role.Button,
        onClick = gate.first(entry.onClick),
    )
    val named = Modifier.semantics {
        contentDescription = entry.label
        if (entry.isActive) selected = true
    }
    Box(
        modifier = modifier.then(
            Modifier
                .alpha(disabledAlphaOf(isDisabled = !entry.isEnabled, alpha = style.disabledAlpha))
                .size(style.itemSize.scaledWithText() * scale)
                .surface(shape = style.itemShape, color = fill)
                .focusOutline(source = source, shape = style.itemShape)
                .then(gate.item(isTabbable && entry.isEnabled))
                .hoverable(interactionSource = source, enabled = entry.isEnabled)
                .pressableCursor(enabled = entry.isEnabled)
                .focusAnchor()
                .then(pressing)
                .then(named),
        ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides style.contentColor,
            LocalIconStyle provides IconStyle(size = style.iconSize * scale),
            content = entry.icon,
        )
    }
}
