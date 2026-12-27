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

package com.davils.kiro.ui.components.primitive.navbar

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.indicator.EdgeLayout
import com.davils.kiro.ui.components.primitive.indicator.IndicatorEdges
import com.davils.kiro.ui.components.primitive.indicator.slidingIndicator
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.roving.RovingFocusEffect
import com.davils.kiro.ui.components.primitive.roving.rememberRovingFocus
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

@Composable
internal fun <T> NavBar(
    entries: List<NavBarEntry<T>>,
    selected: T,
    onSelectedChange: (T) -> Unit,
    orientation: Orientation,
    look: NavBarLook,
    modifier: Modifier,
) {
    val chosen = entries.indexOfFirst { entry -> entry.value == selected }
    val enabled = entries.map { entry -> entry.isEnabled }
    val stop = rovingStop(preferred = chosen, isEnabled = enabled)
    val roving = rememberRovingFocus(entries.map { entry -> entry.value })
    val edges = remember { mutableStateOf(emptyList<IndicatorEdges>()) }
    val keys = Modifier.rovingKeys(
        orientation = orientation,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { enabled },
        current = { roving.focused.takeIf { index -> index >= 0 } ?: stop },
        onTarget = { index ->
            roving.ask(index)
            onSelectedChange(entries[index].value)
        },
    )
    RovingFocusEffect(roving = roving, stop = chosen)
    val track = Modifier
        .selectableGroup()
        .then(keys)
        .surface(shape = look.shape, color = look.containerColor, border = look.border)
        .padding(look.padding)
        .slidingIndicator(
            target = edges.value.getOrNull(chosen),
            orientation = orientation,
            mark = look.indicator,
            leading = look.indicatorLeading,
            trailing = look.indicatorTrailing,
        )
    Layout(
        content = {
            entries.forEachIndexed { index, entry ->
                key(roving.keys[index]) {
                    NavBarItem(
                        entry = entry,
                        isSelected = index == chosen,
                        isTabbable = index == stop,
                        look = look,
                        modifier = roving.item(index),
                        onSelect = { onSelectedChange(entry.value) },
                    )
                }
            }
        },
        modifier = modifier.then(track),
        measurePolicy = remember(orientation, look.gap) {
            EdgeLayout(orientation = orientation, gap = look.gap, edges = edges)
        },
    )
}

@Composable
private fun <T> NavBarItem(
    entry: NavBarEntry<T>,
    isSelected: Boolean,
    isTabbable: Boolean,
    look: NavBarLook,
    modifier: Modifier,
    onSelect: () -> Unit,
) {
    val gate = rememberFocusGate()
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isDisabled = !entry.isEnabled, isSelected = isSelected)
    val content by animateColor(targetValue = look.content.resolve(state), animationSpec = look.colorAnimation)
    val isLit = state.isHovered && entry.isEnabled && !isSelected
    val hover by animateColor(
        targetValue = look.hoverColor.takeIf { isLit } ?: Color.Transparent,
        animationSpec = look.colorAnimation,
    )
    val choosing = Modifier.selectable(
        selected = isSelected,
        interactionSource = source,
        indication = null,
        enabled = entry.isEnabled,
        role = Role.Tab,
        onClick = gate.first(onSelect),
    )
    val described = entry.description?.let { text -> Modifier.semantics { contentDescription = text } } ?: Modifier
    Box(
        modifier = modifier.then(
            Modifier
                .alpha(disabledAlphaOf(isDisabled = !entry.isEnabled, alpha = look.disabledAlpha))
                .heightIn(min = look.itemHeight.scaledWithText())
                .widthIn(min = look.itemMinWidth.scaledWithText())
                .surface(shape = look.itemShape, color = hover)
                .focusOutline(source = source, shape = look.itemShape)
                .then(gate.item(isTabbable && entry.isEnabled))
                .hoverable(interactionSource = source, enabled = entry.isEnabled)
                .pressableCursor(enabled = entry.isEnabled)
                .focusAnchor()
                .then(choosing)
                .then(described)
                .padding(horizontal = look.itemPadding),
        ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides look.textStyle,
            LocalIconStyle provides IconStyle(size = look.iconSize),
        ) {
            entry.content()
        }
    }
}
