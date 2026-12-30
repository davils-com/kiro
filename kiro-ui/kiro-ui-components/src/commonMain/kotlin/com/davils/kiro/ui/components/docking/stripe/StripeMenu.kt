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

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.core.accessibility.scaledWithText

@Composable
internal fun StripeMenu(edge: DockEdge, panels: List<DockPanel>, scene: DockScene) {
    val style = scene.style.stripes
    val label = scene.style.texts.icons
    var isOpen by remember { mutableStateOf(false) }
    val titles = panels.associate { panel -> panel.view to scene.item(panel.view).title }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { expanded -> isOpen = expanded },
        trigger = {
            Button(
                onClick = { isOpen = !isOpen },
                modifier = Modifier.size(style.buttonSize.scaledWithText()).semantics { contentDescription = label },
                style = style.more,
            ) { Icon(icon = style.moreIcon, placement = IconPlacement.Inline) }
        },
        placement = Placement(side = edge.inner, align = Align.Start),
        style = scene.style.menu.menu,
    ) {
        panels.forEach { panel ->
            checkbox(
                label = titles.getValue(panel.view),
                checked = panel.isIconShown,
                onCheckedChange = { isShown -> scene.state.showIcon(view = panel.view, isShown = isShown) },
                key = panel.view,
            )
        }
    }
}
