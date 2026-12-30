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

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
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
import com.davils.kiro.ui.components.docking.style.DockBadge
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

@Composable
internal fun DockTab(view: String, state: DockTabState, scene: DockScene) {
    val item = scene.item(view)
    val place = remember { BringIntoViewRequester() }
    LaunchedEffect(state.isShown) { if (state.isShown) place.bringIntoView() }
    ContextMenu(
        menu = rememberViewMenu(view = view, item = item, scene = scene),
        modifier = Modifier.fillMaxHeight().bringIntoViewRequester(place),
        style = scene.style.menu,
    ) { TabFace(view = view, item = item, state = state, scene = scene) }
}

@Composable
private fun TabFace(view: String, item: DockItem, state: DockTabState, scene: DockScene) {
    val style = scene.style.tabs
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val gate = rememberFocusGate()
    LaunchedEffect(state.isFocusRequested) { if (state.isFocusRequested) requester.requestFocus() }
    val interaction = source.collectInteractionState(isSelected = state.isShown)
    val colors = style.colors.animate(state = interaction, animation = style.colorAnimation)
    val close = { scene.state.close(listOf(view)) }
    val select = Modifier.pressableCursor().focusAnchor(view).selectable(
        selected = state.isShown,
        interactionSource = source,
        indication = null,
        role = Role.Tab,
        onClick = gate.first { scene.state.change { layout -> layout.open(view) } },
    )
    val ring = Border(width = style.ringWidth, color = colors.ring)
    val face = Modifier
        .fillMaxHeight()
        .surface(shape = RectangleShape, color = colors.container, ring = ring)
        .indicator(line = lineOf(state = state, scene = scene))
        .dropMark(area = scene.area, kind = DropKind.Tab, id = view)
        .dragHandle(view = view, item = item, drag = scene.state.drag)
        .then(closing(item = item, scene = scene, onClose = close))
        .focusRequester(requester)
        .then(gate.item(state.isShown))
        .hoverable(source)
        .then(select)
        .padding(horizontal = style.horizontalPadding)
    Row(
        modifier = face,
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colors.content,
            LocalIconStyle provides IconStyle(size = style.iconSize),
        ) {
            item.icon?.let { icon -> Icon(icon = icon, contentDescription = null) }
            Text(
                text = item.title,
                modifier = Modifier.widthIn(max = style.maxWidth.scaledWithText()),
                style = style.textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        item.badge?.let { badge -> DockBadge(text = badge, style = scene.style.badge) }
        if (item.isClosable) CloseButton(scene = scene, onClose = close)
    }
}

@Composable
private fun CloseButton(scene: DockScene, onClose: () -> Unit) {
    val style = scene.style.tabs
    Button(
        onClick = onClose,
        modifier = Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {},
        style = style.close,
    ) { Icon(icon = style.closeIcon, placement = IconPlacement.Inline) }
}

private fun closing(item: DockItem, scene: DockScene, onClose: () -> Unit): Modifier {
    if (!item.isClosable) return Modifier
    val label = scene.style.texts.closeNamed(item.title)
    val action = CustomAccessibilityAction(label = label) {
        onClose()
        true
    }
    return Modifier
        .semantics { customActions = listOf(action) }
        .onKeyEvent { event -> event.isDelete().also { isClosing -> if (isClosing) onClose() } }
        .pointerInput(onClose) { awaitPointerEventScope { while (true) if (isMiddleClick()) onClose() } }
}

private fun KeyEvent.isDelete(): Boolean = type == KeyEventType.KeyDown && key == Key.Delete && !isChord

private suspend fun AwaitPointerEventScope.isMiddleClick(): Boolean {
    val event = awaitPointerEvent()
    val isPressed = event.type == PointerEventType.Press && event.buttons.isTertiaryPressed
    if (isPressed) event.changes.forEach { change -> change.consume() }
    return isPressed
}

private fun lineOf(state: DockTabState, scene: DockScene): Border? {
    val style = scene.style.tabs
    val shown = style.indicator.takeIf { state.isUsed } ?: style.restingIndicator
    return shown.takeIf { state.isShown }
}

private fun Modifier.indicator(line: Border?): Modifier = drawWithContent {
    drawContent()
    line?.let { border ->
        val height = border.width.toPx()
        val place = Offset(x = 0f, y = size.height - height)
        drawRect(color = border.color, topLeft = place, size = Size(width = size.width, height = height))
    }
}
