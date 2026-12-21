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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.field.FieldState
import com.davils.kiro.ui.components.field.LocalField
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.indicator.EdgeLayout
import com.davils.kiro.ui.components.primitive.indicator.IndicatorEdges
import com.davils.kiro.ui.components.primitive.indicator.SlidingIndicatorState
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.layout.InlineScopeImpl
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

/**
 * A segmented control: a short row of options of which exactly one is chosen, marked by an indicator that slides to it.
 *
 * Use it to switch between a few views or modes that fit on one line, such as a list and a grid; for more options or
 * longer texts a select reads better. The group is a radio group: it takes the focus once, on the chosen segment, and
 * the arrow keys choose the neighbor. A group with a fixed width shares it equally between its segments.
 *
 * @param T the type of the values that identify the segments.
 * @param selected the value of the chosen segment.
 * @param onSelectedChange called with the value of a segment when it is chosen.
 * @param modifier the modifier of the group.
 * @param enabled whether a segment can be chosen.
 * @param orientation whether the segments lie in a row or in a column.
 * @param variant the variant, which selects the default look.
 * @param style the look of the group; `segmentGroupStyle(variant, SegmentGroupSize.Sm)` gives another size.
 * @param content the segments, declared in the scope with [SegmentGroupScope.segment].
 * @since 1.0.0
 */
@Composable
public fun <T> SegmentGroup(
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    orientation: Orientation = Orientation.Horizontal,
    variant: SegmentGroupVariant = SegmentGroupVariant.Default,
    style: SegmentGroupStyle = segmentGroupStyle(variant),
    content: SegmentGroupScope<T>.() -> Unit,
) {
    val entries = SegmentGroupScopeImpl<T>().apply(content).entries
    val chosen = entries.indexOfFirst { entry -> entry.value == selected }
    val requesters = remember(entries.size) { List(entries.size) { FocusRequester() } }
    val edges = remember { mutableStateOf(emptyList<IndicatorEdges>()) }
    var focused by remember { mutableIntStateOf(-1) }
    var pending by remember { mutableIntStateOf(-1) }
    val keys = Modifier.rovingKeys(
        orientation = orientation,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { entries.map { entry -> entry.isEnabled && enabled } },
        current = { focused.takeIf { index -> index >= 0 } ?: chosen },
        onTarget = { index ->
            pending = index
            onSelectedChange(entries[index].value)
        },
    )
    LaunchedEffect(key1 = pending, key2 = chosen) {
        if (pending == chosen && chosen >= 0) {
            requesters[chosen].requestFocus()
            pending = -1
        }
    }
    val track = Modifier
        .fieldControl()
        .selectableGroup()
        .then(keys)
        .surface(shape = style.shape, color = style.trackColor, border = style.trackBorder)
        .padding(style.padding)
        .then(indicatorOf(target = edges.value.getOrNull(chosen), orientation = orientation, style = style))
    Layout(
        content = {
            CompositionLocalProvider(LocalField provides FieldState()) {
                entries.forEachIndexed { index, entry ->
                    Segment(
                        entry = entry,
                        isSelected = index == chosen,
                        isTabbable = index == maxOf(a = chosen, b = 0),
                        isEnabled = enabled && entry.isEnabled,
                        style = style,
                        modifier = Modifier
                            .focusRequester(requesters[index])
                            .onFocusChanged { focus -> if (focus.isFocused) focused = index },
                        onSelect = { onSelectedChange(entry.value) },
                    )
                }
            }
        },
        modifier = modifier.then(track),
        measurePolicy = remember(orientation, style.gap) {
            EdgeLayout(orientation = orientation, gap = style.gap, edges = edges)
        },
    )
}

@Composable
private fun <T> Segment(
    entry: SegmentEntry<T>,
    isSelected: Boolean,
    isTabbable: Boolean,
    isEnabled: Boolean,
    style: SegmentGroupStyle,
    modifier: Modifier,
    onSelect: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isDisabled = !isEnabled, isSelected = isSelected)
    val content by animateColor(targetValue = style.content.resolve(state), animationSpec = style.colorAnimation)
    val isLit = state.isHovered && isEnabled && !isSelected
    val hover by animateColor(
        targetValue = style.hoverColor.takeIf { isLit } ?: Color.Transparent,
        animationSpec = style.colorAnimation,
    )
    val choosing = Modifier.selectable(
        selected = isSelected,
        interactionSource = source,
        indication = null,
        enabled = isEnabled,
        role = Role.RadioButton,
        onClick = onSelect,
    )
    Row(
        modifier = modifier.then(
            Modifier
                .alpha(disabledAlphaOf(isDisabled = !isEnabled, alpha = style.disabledAlpha))
                .heightIn(min = style.segmentHeight.scaledWithText())
                .surface(shape = style.segmentShape, color = hover)
                .focusOutline(source = source, shape = style.segmentShape)
                .focusProperties { canFocus = isTabbable && isEnabled }
                .hoverable(interactionSource = source, enabled = isEnabled)
                .pressableCursor(enabled = isEnabled)
                .focusAnchor()
                .then(choosing)
                .padding(horizontal = style.segmentPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.contentGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides style.textStyle,
            LocalIconStyle provides IconStyle(size = style.iconSize),
        ) {
            InlineScopeImpl(rowScope = this, edgeInset = Dp.Hairline).run { entry.content(this) }
        }
    }
}

@Composable
private fun indicatorOf(target: IndicatorEdges?, orientation: Orientation, style: SegmentGroupStyle): Modifier {
    val indicator = remember { SlidingIndicatorState() }
    LaunchedEffect(key1 = target, key2 = style.indicatorLeading, key3 = style.indicatorTrailing) {
        target?.let { edges ->
            indicator.moveTo(target = edges, leading = style.indicatorLeading, trailing = style.indicatorTrailing)
        }
    }
    if (target == null) return Modifier
    return Modifier.drawBehind {
        if (indicator.isPlaced) {
            drawIndicator(
                start = indicator.start.value,
                end = indicator.end.value,
                orientation = orientation,
                style = style,
            )
        }
    }
}
