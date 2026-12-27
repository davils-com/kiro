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

package com.davils.kiro.ui.components.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.roving.rovingMoveOf
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.primitive.roving.rovingTarget
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.layout.naturalWidth

/**
 * Shows a list of tabs and the content of the selected tab.
 *
 * The list sits above the content in a horizontal layout and at its start in a vertical one. The arrow keys of the
 * orientation select the next or the previous enabled tab, wrapping around at the ends, and Home and End select the
 * first or the last one; the focus moves with the selection. In a right to left layout the left and right arrows are
 * mirrored.
 *
 * @param T the type of the values that identify the tabs.
 * @param selected the value of the selected tab.
 * @param onSelectedChange called with the value of the tab that the user selects.
 * @param modifier the modifier of the tabs as a whole.
 * @param listModifier the modifier of the list of tabs.
 * @param orientation whether the tabs are listed in a row or in a column.
 * @param variant the variant of the tabs, which sets their default style.
 * @param style the style of the tabs.
 * @param content adds the tabs through [TabsScope.tab].
 * @since 1.0.0
 */
@Composable
public fun <T> Tabs(
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    listModifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    variant: TabsVariant = TabsVariant.Default,
    style: TabsStyle = tabsStyle(variant),
    content: TabsScope<T>.() -> Unit,
) {
    val entries = TabsScopeImpl<T>().apply(content).entries
    val places = itemKeysOf(entries.map { entry -> entry.value })
    val requested = remember { ItemPlace() }
    requested.bind(places)
    val current = entries.indexOfFirst { entry -> entry.value == selected }
    val stop = rovingStop(preferred = current, isEnabled = entries.map { entry -> entry.isEnabled })
    val keys = keysOf(entries = entries, start = maxOf(a = stop, b = 0), orientation = orientation) { index ->
        requested.index = index
        onSelectedChange(entries[index].value)
    }
    val list = Modifier
        .then(listModifier)
        .then(sizeOf(orientation = orientation, style = style))
        .surface(shape = style.listShape, color = style.listContainer)
        .padding(style.listPadding)
        .selectableGroup()
        .then(keys)
    val panels = panelsOf(entries = entries, current = current, orientation = orientation, style = style)
    val triggers: @Composable (Modifier) -> Unit = { each ->
        entries.forEachIndexed { index, entry ->
            key(places[index]) {
                TabTrigger(
                    entry = entry,
                    state = TabState(
                        isSelected = index == current,
                        isTabbable = index == stop,
                        isFocusRequested = index == requested.index,
                    ),
                    orientation = orientation,
                    modifier = each,
                    onSelect = { onSelectedChange(entry.value) },
                    style = style,
                )
            }
        }
    }
    when (orientation) {
        Orientation.Horizontal -> {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.gap)) {
                Row(modifier = list, horizontalArrangement = Arrangement.spacedBy(style.listGap)) {
                    triggers(Modifier.weight(1f))
                }
                panels()
            }
        }

        Orientation.Vertical -> {
            Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(style.gap)) {
                Column(modifier = list, verticalArrangement = Arrangement.spacedBy(style.listGap)) {
                    triggers(Modifier.fillMaxWidth())
                }
                panels()
            }
        }
    }
}

@Composable
private fun <T> keysOf(
    entries: List<TabEntry<T>>,
    start: Int,
    orientation: Orientation,
    onMove: (Int) -> Unit,
): Modifier {
    val enabled = entries.map { entry -> entry.isEnabled }
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    return Modifier.onKeyEvent { event ->
        val move = rovingMoveOf(key = event.key, orientation = orientation, isReversed = isReversed)
            ?.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
        val target = move?.let { step -> rovingTarget(move = step, current = start, isEnabled = enabled) }
        target?.let(onMove)
        target != null
    }
}

@Composable
private fun sizeOf(orientation: Orientation, style: TabsStyle): Modifier = when (orientation) {
    Orientation.Horizontal -> Modifier.naturalWidth().heightIn(min = style.listHeight.scaledWithText())
    Orientation.Vertical -> Modifier.naturalWidth()
}
