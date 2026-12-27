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

package com.davils.kiro.ui.components.navigationmenu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuNesting
import com.davils.kiro.ui.components.menu.MenuPanel
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.menu.menuStyle
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.item.HoverPlace
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.item.rememberPerItem
import com.davils.kiro.ui.components.primitive.motion.turnBy
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.hoverTracking
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.roving.rovingMoveOf
import com.davils.kiro.ui.components.primitive.roving.rovingTarget
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle
import kotlinx.coroutines.delay

private const val HALF_TURN: Float = 180f

/**
 * Shows a row of navigation triggers, such as the main navigation of a website, whose items open panels below them.
 *
 * Hovering over an item with a panel opens it after the open delay of [style], and leaving the item and its panel
 * closes it after the close delay; clicking an item opens or closes its panel. The arrow keys move the focus between
 * the triggers and Escape closes the open panel.
 *
 * @param modifier the modifier of the row.
 * @param style the style of the navigation menu.
 * @param content declares the items, links and menus of the row.
 * @since 1.0.0
 */
@Composable
public fun NavigationMenu(
    modifier: Modifier = Modifier,
    style: NavigationMenuStyle = navigationMenuStyle(),
    content: NavigationMenuScope.() -> Unit,
) {
    val entries = NavigationMenuScopeImpl().apply(content).entries
    val keys = itemKeysOf(entries.map { entry -> entry.key })
    val opened = remember { ItemPlace() }
    val hovered = remember { HoverPlace() }
    val held = remember { ItemPlace() }
    opened.bind(keys = keys, isKept = { index -> entries[index].hasPanel })
    hovered.bind(keys)
    held.bind(keys)
    var panelHovers by remember { mutableIntStateOf(0) }
    val onPanelHover = { isOver: Boolean -> panelHovers = panelHovers.counted(isOver) }
    val wanted = hovered.index?.takeIf(entries::hasPanel) ?: opened.index.takeIf { panelHovers > 0 }
    LaunchedEffect(wanted?.let(keys::get)) {
        delay(style.openDelay.takeIf { wanted != null } ?: style.closeDelay)
        opened.index = wanted
    }
    val requesters = rememberPerItem(keys) { FocusRequester() }
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val moves = Modifier.onPreviewKeyEvent { event ->
        val target = targetOf(event = event, current = held.index ?: 0, count = entries.size, isReversed = isReversed)
        target?.let { index -> requesters[index].requestFocus() }
        val isClosing = event.type == KeyEventType.KeyDown && event.key == Key.Escape && opened.index != null
        if (isClosing) opened.index = null
        target != null || isClosing
    }
    val tracked = modifier.then(moves).pointerTracking(hovered::track)
    Row(modifier = tracked, verticalAlignment = Alignment.CenterVertically) {
        entries.forEachIndexed { index, entry ->
            key(keys[index]) {
                Box {
                    NavigationTrigger(
                        entry = entry,
                        isOpen = opened.index == index,
                        focusRequester = requesters[index],
                        onFocused = { held.index = index },
                        style = style,
                        onHover = { isOver -> hovered.point(index = index, isOver = isOver) },
                        onClick = {
                            entry.onClick?.invoke()
                            opened.index = index.takeIf { opened.index != index && entry.hasPanel }
                        },
                    )
                    EntryPanel(
                        entry = entry,
                        isOpen = opened.index == index,
                        style = style,
                        onHover = onPanelHover,
                        onOutside = { if (hovered.index != index) opened.take(index = index, isTaken = false) },
                        onClose = { opened.take(index = index, isTaken = false) },
                    )
                }
            }
        }
    }
}

private fun Int.counted(isOver: Boolean): Int = (this + (1.takeIf { isOver } ?: -1)).coerceAtLeast(0)

private fun List<NavigationEntry>.hasPanel(index: Int): Boolean = getOrNull(index)?.hasPanel == true

private fun targetOf(event: KeyEvent, current: Int, count: Int, isReversed: Boolean): Int? {
    if (event.type != KeyEventType.KeyDown || event.isChord) return null
    val move = rovingMoveOf(key = event.key, orientation = Orientation.Horizontal, isReversed = isReversed)
    return move?.let { step -> rovingTarget(move = step, current = current, isEnabled = List(count) { true }) }
}

@Composable
private fun EntryPanel(
    entry: NavigationEntry,
    isOpen: Boolean,
    style: NavigationMenuStyle,
    onHover: (Boolean) -> Unit,
    onOutside: () -> Unit,
    onClose: () -> Unit,
) {
    val menuPanel = entry.menu?.let { menu -> menuPanelOf(menu = menu, onHover = onHover, onClose = onClose) }
    val content = entry.content ?: menuPanel ?: return
    NavigationPanel(
        isOpen = isOpen,
        style = style,
        width = (entry.width ?: style.panelWidth).takeIf { entry.menu == null },
        onHover = onHover,
        onDismiss = onOutside,
        content = content,
    )
}

private fun menuPanelOf(
    menu: List<MenuEntry>,
    onHover: (Boolean) -> Unit,
    onClose: () -> Unit,
): @Composable ColumnScope.() -> Unit = {
    val style = menuStyle()
    MenuPanel(
        entries = menu,
        controller = remember { MenuController() },
        minWidth = style.minWidth,
        panelStyle = style.panel,
        style = style,
        onCloseAll = onClose,
        isFocusRequested = false,
        nesting = MenuNesting(isSubFocusable = false, onHover = onHover),
    )
}

@Composable
private fun NavigationPanel(
    isOpen: Boolean,
    style: NavigationMenuStyle,
    width: Dp?,
    onHover: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    OverlayPopup(
        isOpen = isOpen,
        placement = Placement(align = Align.Start, sideOffset = style.sideOffset),
        isFocusable = false,
        onDismiss = onDismiss,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides style.panel.content,
            LocalTextStyle provides style.linkTextStyle,
        ) {
            val frame = width?.let { wide -> Modifier.width(wide.scaledWithText()).panel(style.panel) } ?: Modifier
            Column(modifier = Modifier.hoverTracking(onHover = onHover).then(frame), content = content)
        }
    }
}

@Composable
private fun NavigationTrigger(
    entry: NavigationEntry,
    isOpen: Boolean,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    style: NavigationMenuStyle,
    onHover: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    LaunchedEffect(isHovered) { onHover(isHovered) }
    val turn = animateFloatAsState(
        targetValue = HALF_TURN.takeIf { isOpen } ?: 0f,
        animationSpec = theme.sizeTransition(),
    )
    val container = backgroundOf(
        isHovered = isHovered || isFocusVisible,
        isOpen = isOpen || entry.isActive,
        style = style,
    )
    Row(
        modifier = Modifier
            .heightIn(min = style.triggerHeight.scaledWithText())
            .surface(shape = style.triggerShape, color = container)
            .focusRequester(focusRequester)
            .onFocusChanged { focus -> if (focus.isFocused) onFocused() }
            .hoverable(interactionSource = source)
            .expandable(isExpanded = isOpen, enabled = entry.hasPanel) { onClick() }
            .then(pressable(source = source, onClick = onClick))
            .padding(horizontal = style.triggerHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.chevronGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = entry.label, style = style.triggerTextStyle)
        if (entry.hasPanel) {
            CompositionLocalProvider(LocalIconStyle provides IconStyle(size = style.chevronSize)) {
                Icon(icon = style.chevron, contentDescription = null, modifier = Modifier.turnBy(turn))
            }
        }
    }
}

/**
 * Shows a clickable link in a panel of a [NavigationMenu], such as a title above a short description, with the
 * background of the hovered or open trigger while it is hovered or active.
 *
 * @param onClick called when the link is clicked.
 * @param modifier the modifier of the link.
 * @param isActive whether the link leads to the current page.
 * @param style the style of the navigation menu.
 * @param content the content of the link, laid out in a column.
 * @since 1.0.0
 */
@Composable
public fun NavigationMenuLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    style: NavigationMenuStyle = navigationMenuStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val container = backgroundOf(isHovered = isHovered || isFocusVisible, isOpen = isActive, style = style)
    Column(
        modifier = modifier.then(
            Modifier
                .surface(shape = style.linkShape, color = container)
                .hoverable(interactionSource = source)
                .then(pressable(source = source, onClick = onClick))
                .padding(style.linkPadding),
        ),
        verticalArrangement = Arrangement.spacedBy(style.linkGap),
        content = content,
    )
}

private fun backgroundOf(isHovered: Boolean, isOpen: Boolean, style: NavigationMenuStyle): Color {
    if (isHovered) return style.hover
    return style.open.takeIf { isOpen } ?: Color.Transparent
}

@Composable
private fun pressable(source: MutableInteractionSource, onClick: () -> Unit): Modifier = Modifier
    .pressableCursor()
    .focusAnchor()
    .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
