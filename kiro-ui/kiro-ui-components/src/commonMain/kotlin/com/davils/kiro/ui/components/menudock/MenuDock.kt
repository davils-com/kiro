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

package com.davils.kiro.ui.components.menudock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.indicator.IndicatorMark
import com.davils.kiro.ui.components.primitive.navbar.NavBar
import com.davils.kiro.ui.components.primitive.navbar.NavBarEntry
import com.davils.kiro.ui.components.primitive.navbar.NavBarLook
import com.davils.kiro.ui.components.text.Text

/**
 * A bar of labelled icons for the places of an application, in a row or in a column, of which exactly one is chosen
 * and marked by a line that slides to it.
 *
 * In a row every icon stands above its label and the line runs below the chosen item; in a column the icon stands
 * before its label and the line runs along the start edge. The dock is a list of tabs: it takes the focus once, on the
 * chosen item, the arrow keys of its direction choose the neighbor and Home and End the first and the last one.
 *
 * @param T the type of the values that identify the items.
 * @param selected the value of the chosen item.
 * @param onSelectedChange called with the value of an item when it is chosen.
 * @param modifier the modifier of the dock.
 * @param orientation whether the items lie in a row or in a column.
 * @param style the look of the dock; `menuDockStyle(MenuDockSize.Sm)` gives another size.
 * @param content the items, declared in the scope with [MenuDockScope.item].
 * @since 1.0.0
 */
@Composable
public fun <T> MenuDock(
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    style: MenuDockStyle = menuDockStyle(),
    content: MenuDockScope<T>.() -> Unit,
) {
    val entries = MenuDockScopeImpl<T>().apply(content).entries
    NavBar(
        entries = entries.map { entry ->
            NavBarEntry(value = entry.value, isEnabled = entry.isEnabled, description = null) {
                MenuDockItem(entry = entry, orientation = orientation, style = style)
            }
        },
        selected = selected,
        onSelectedChange = onSelectedChange,
        orientation = orientation,
        look = lookOf(style = style, orientation = orientation),
        modifier = modifier,
    )
}

@Composable
private fun <T> MenuDockItem(entry: MenuDockEntry<T>, orientation: Orientation, style: MenuDockStyle) {
    when (orientation) {
        Orientation.Horizontal -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(style.contentGap, Alignment.CenterVertically),
            ) {
                entry.icon()
                Text(text = entry.label)
            }
        }

        Orientation.Vertical -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(style.rowGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                entry.icon()
                Text(text = entry.label)
            }
        }
    }
}

private fun lookOf(style: MenuDockStyle, orientation: Orientation): NavBarLook = NavBarLook(
    padding = style.padding,
    gap = style.gap,
    shape = style.shape,
    containerColor = style.containerColor,
    border = style.border,
    itemHeight = heightOf(style = style, orientation = orientation),
    itemMinWidth = style.itemMinWidth,
    itemPadding = style.itemPadding,
    itemShape = style.itemShape,
    textStyle = style.textStyle,
    iconSize = style.iconSize,
    content = style.content,
    hoverColor = style.hoverColor,
    indicator = IndicatorMark(
        color = style.indicatorColor,
        shape = style.indicatorShape,
        thickness = style.indicatorThickness,
        length = Dp.Unspecified,
        isLeading = orientation == Orientation.Vertical,
    ),
    indicatorLeading = style.indicatorLeading,
    indicatorTrailing = style.indicatorTrailing,
    colorAnimation = style.colorAnimation,
    disabledAlpha = style.disabledAlpha,
)

private fun heightOf(style: MenuDockStyle, orientation: Orientation): Dp = when (orientation) {
    Orientation.Horizontal -> style.itemHeight
    Orientation.Vertical -> style.rowHeight
}
