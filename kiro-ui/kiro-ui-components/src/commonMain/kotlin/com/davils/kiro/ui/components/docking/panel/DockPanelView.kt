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
package com.davils.kiro.ui.components.docking.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.dragHandle
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.menu.rememberViewMenu
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.icons.IconGraphic

@Composable
internal fun DockPanelView(view: String, scene: DockScene) {
    val item = scene.item(view)
    val style = scene.style.panels
    val panel = Modifier
        .fillMaxSize()
        .background(style.container)
        .dropMark(area = scene.area, kind = DropKind.Panel, id = view)
        .pane(title = item.title)
        .focusRegion()
    Column(modifier = panel) {
        Header(view = view, item = item, scene = scene)
        Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) { scene.contents.of(view)() }
    }
}

@Composable
private fun Header(view: String, item: DockItem, scene: DockScene) {
    val style = scene.style.panels
    val menu = rememberViewMenu(view = view, item = item, scene = scene)
    ContextMenu(menu = menu, style = scene.style.menu) {
        val row = Modifier
            .panelHead(style)
            .dragHandle(view = view, item = item, drag = scene.state.drag)
            .padding(horizontal = style.headerPadding)
        Row(
            modifier = row,
            horizontalArrangement = Arrangement.spacedBy(style.headerGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.title,
                modifier = Modifier.weight(1f),
                color = style.titleColor,
                style = style.titleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            item.actions?.invoke(this)
            Controls(view = view, item = item, scene = scene)
        }
    }
}

@Composable
private fun Controls(view: String, item: DockItem, scene: DockScene) {
    val style = scene.style.panels
    val texts = scene.style.texts
    var isOpen by remember { mutableStateOf(false) }
    val menu = rememberViewMenu(view = view, item = item, scene = scene)
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { expanded -> isOpen = expanded },
        trigger = {
            Control(icon = style.moreIcon, label = texts.actions(item.title), scene = scene) { isOpen = !isOpen }
        },
        style = scene.style.menu.menu,
        content = menu,
    )
    Control(icon = style.hideIcon, label = texts.hide, scene = scene) { scene.state.hide(view) }
}

@Composable
private fun Control(icon: IconGraphic, label: String, scene: DockScene, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        style = scene.style.panels.controls,
    ) { Icon(icon = icon, placement = IconPlacement.Inline) }
}
