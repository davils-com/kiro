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
package com.davils.kiro.ui.components.docking.stripe

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.style.lineTowardsArea
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.core.focus.focusRegion

@Composable
internal fun DockStripe(edge: DockEdge, scene: DockScene) {
    val held = scene.layout.panels.filter { panel -> panel.edge == edge && edge in scene.area.edges }
    if (held.isEmpty()) return
    val panels = held.filter { panel -> panel.isIconShown }
    val style = scene.style.stripes
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val orientation = Orientation.Horizontal.takeIf { edge == DockEdge.Bottom } ?: Orientation.Vertical
    val requested = remember { ItemPlace() }
    requested.bind(itemKeysOf(panels.map { panel -> panel.view }))
    val stops = remember { ItemPlace() }
    stops.bind(itemKeysOf(panels.map { panel -> panel.view }))
    val stop = stops.index ?: 0
    val base = Modifier
        .background(style.container)
        .lineTowardsArea(line = style.line, edge = edge, isReversed = isReversed)
        .dropMark(area = scene.area, kind = DropKind.Stripe, id = edge)
        .focusRegion()
        .rovingKeys(
            orientation = orientation,
            isReversed = isReversed,
            isEnabled = { panels.map { _ -> true } },
            current = { stop },
            onTarget = { index ->
                stops.index = index
                requested.index = index
            },
        )
    val buttons: @Composable () -> Unit = {
        panels.forEachIndexed { index, panel ->
            key(panel.view) {
                StripeButton(
                    panel = panel,
                    state = StripeButtonState(isTabbable = index == stop, isFocusRequested = index == requested.index),
                    scene = scene,
                    onFocus = { stops.index = index },
                )
            }
        }
    }
    Icons(orientation = orientation, modifier = base, scene = scene) {
        buttons()
        StripeMenu(edge = edge, panels = held, scene = scene)
    }
}

@Composable
private fun Icons(orientation: Orientation, modifier: Modifier, scene: DockScene, buttons: @Composable () -> Unit) {
    val style = scene.style.stripes
    val scroll = rememberScrollState()
    val gap = Arrangement.spacedBy(style.gap)
    when (orientation) {
        Orientation.Horizontal -> {
            val row = Modifier.horizontalScroll(scroll).padding(style.padding)
            Row(modifier = modifier.fillMaxWidth().then(row), horizontalArrangement = gap) { buttons() }
        }

        Orientation.Vertical -> {
            val column = Modifier.verticalScroll(scroll).padding(style.padding)
            Column(modifier = modifier.fillMaxHeight().then(column), verticalArrangement = gap) { buttons() }
        }
    }
}
