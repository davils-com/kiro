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

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.dragHandle
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.menu.rememberViewMenu
import com.davils.kiro.ui.components.docking.style.DockBadge
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

@Composable
internal fun StripeButton(panel: DockPanel, state: StripeButtonState, scene: DockScene, onFocus: () -> Unit) {
    val item = scene.item(panel.view)
    ContextMenu(menu = rememberViewMenu(view = panel.view, item = item, scene = scene), style = scene.style.menu) {
        Tooltip(
            tooltip = { Text(item.title) },
            placement = Placement(side = panel.edge.inner),
            style = scene.style.stripes.tooltip,
        ) {
            Box(modifier = Modifier.onFocusChanged { focus -> if (focus.hasFocus) onFocus() }) {
                StripeFace(panel = panel, item = item, state = state, scene = scene)
                val corner = Modifier.align(Alignment.TopEnd)
                item.badge?.let { badge -> DockBadge(text = badge, style = scene.style.badge, modifier = corner) }
            }
        }
    }
}

@Composable
private fun StripeFace(panel: DockPanel, item: DockItem, state: StripeButtonState, scene: DockScene) {
    val style = scene.style.stripes
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val gate = rememberFocusGate()
    LaunchedEffect(state.isFocusRequested) { if (state.isFocusRequested) requester.requestFocus() }
    val interaction = source.collectInteractionState(isSelected = panel.isOpen)
    val colors = style.colors.animate(state = interaction, animation = style.colorAnimation)
    val toggle = Modifier.pressableCursor().focusAnchor(panel.view).toggleable(
        value = panel.isOpen,
        interactionSource = source,
        indication = null,
        role = Role.Button,
        onValueChange = { isOpen ->
            scene.state.change { layout -> layout.toggle(view = panel.view, isOpen = isOpen) }
            scene.state.focus(panel.view.takeIf { isOpen })
        },
    )
    val ring = Border(width = style.ringWidth, color = colors.ring)
    val face = Modifier
        .size(style.buttonSize.scaledWithText())
        .surface(shape = style.buttonShape, color = colors.container, ring = ring)
        .dropMark(area = scene.area, kind = DropKind.Button, id = panel.view)
        .dragHandle(view = panel.view, item = item, drag = scene.state.drag)
        .focusRequester(requester)
        .then(gate.item(state.isTabbable))
        .hoverable(source)
        .then(toggle)
        .semantics { contentDescription = item.title }
    Box(modifier = face, contentAlignment = Alignment.Center) {
        CompositionLocalProvider(
            LocalContentColor provides colors.content,
            LocalIconStyle provides IconStyle(size = style.iconSize),
        ) {
            item.icon?.let { icon -> Icon(icon = icon, contentDescription = null) } ?: Text(item.title.take(1))
        }
    }
}
