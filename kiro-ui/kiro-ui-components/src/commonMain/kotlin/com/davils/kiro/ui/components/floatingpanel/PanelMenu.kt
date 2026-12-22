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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.floating.FloatPlacement

private val places: List<FloatPlacement> = listOf(
    FloatPlacement.TopStart,
    FloatPlacement.TopEnd,
    FloatPlacement.Center,
    FloatPlacement.BottomStart,
    FloatPlacement.BottomEnd,
)

private val mirrors: Map<FloatPlacement, FloatPlacement> = mapOf(
    FloatPlacement.TopStart to FloatPlacement.TopEnd,
    FloatPlacement.TopEnd to FloatPlacement.TopStart,
    FloatPlacement.BottomStart to FloatPlacement.BottomEnd,
    FloatPlacement.BottomEnd to FloatPlacement.BottomStart,
)

@Composable
internal fun PanelMenu(state: FloatingPanelState, title: String, style: FloatingPanelStyle, modifier: Modifier) {
    var isExpanded by remember { mutableStateOf(false) }
    val isMirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isMovable = state.mode != FloatingPanelMode.Maximized
    val isResizable = state.mode == FloatingPanelMode.Floating
    val step = style.largeStep
    DropdownMenu(
        expanded = isExpanded,
        onExpandedChange = { isNowExpanded -> isExpanded = isNowExpanded },
        trigger = { PanelHandle(state = state, title = title, style = style) { isExpanded = !isExpanded } },
        modifier = modifier,
    ) {
        places.forEach { place ->
            val seen = mirrors[place]?.takeIf { isMirrored } ?: place
            item(label = style.moveLabel(seen), onClick = { state.moveTo(place) }, enabled = isMovable)
        }
        separator()
        item(
            label = style.largerLabel,
            onClick = { state.resizeBy(width = step, height = step) },
            enabled = isResizable,
        )
        item(
            label = style.smallerLabel,
            onClick = { state.resizeBy(width = -step, height = -step) },
            enabled = isResizable,
        )
    }
}
