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
package com.davils.kiro.ui.components.docking.group

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.style.lineBelow
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.scrollarea.scrollbar.wheelProxy
import com.davils.kiro.ui.core.accessibility.scaledWithText

@Composable
internal fun DockTabs(group: DockGroup, scene: DockScene) {
    val style = scene.style.tabs
    val scroll = rememberScrollState()
    val requested = remember { ItemPlace() }
    requested.bind(itemKeysOf(group.views))
    val current = group.views.indexOf(group.active)
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Horizontal,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { group.views.map { _ -> true } },
        current = { current },
        onTarget = { index ->
            requested.index = index
            scene.state.change { layout -> layout.open(group.views[index]) }
        },
    )
    val bar = Modifier
        .fillMaxWidth()
        .height(style.height.scaledWithText())
        .background(style.container)
        .lineBelow(style.line)
        .dropMark(area = scene.area, kind = DropKind.Bar, id = group.id)
    Row(modifier = bar, verticalAlignment = Alignment.CenterVertically) {
        val list = Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(wheelProxy(target = scroll, isEnabled = true))
            .horizontalScroll(scroll)
            .selectableGroup()
            .then(keys)
        Row(modifier = list) {
            group.views.forEachIndexed { index, view ->
                key(view) {
                    DockTab(
                        view = view,
                        state = DockTabState(
                            isShown = index == current,
                            isUsed = scene.layout.current == group.id,
                            isFocusRequested = index == requested.index,
                        ),
                        scene = scene,
                    )
                }
            }
        }
        if (scroll.isOverflowing) TabList(group = group, scene = scene)
    }
}

private val ScrollState.isOverflowing: Boolean get() = maxValue in 1 until Int.MAX_VALUE

@Composable
private fun TabList(group: DockGroup, scene: DockScene) {
    val style = scene.style.tabs
    val label = scene.style.texts.tabs
    var isOpen by remember { mutableStateOf(false) }
    val items = group.views.map { view -> view to scene.item(view) }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { expanded -> isOpen = expanded },
        trigger = {
            Button(
                onClick = { isOpen = !isOpen },
                modifier = Modifier.semantics { contentDescription = label },
                style = style.close,
            ) { Icon(icon = style.listIcon, placement = IconPlacement.Inline) }
        },
        style = scene.style.menu.menu,
    ) {
        items.forEach { [view, item] ->
            radio(
                label = item.title,
                value = view,
                selected = group.active,
                onSelect = { _ ->
                    scene.state.change { layout -> layout.open(view) }
                    scene.state.focus(view)
                },
                icon = item.icon,
            )
        }
    }
}
