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

package com.davils.kiro.ui.components.menubar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuPanel
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.item.rememberPerItem
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor

/**
 * A row of menu triggers, each opening a dropdown menu below it.
 *
 * Once a menu is open, moving the pointer over another trigger opens its menu instead. The arrow keys move between the
 * triggers and the open menus, following the layout direction.
 *
 * @param modifier the modifier of the menubar.
 * @param variant the variant, which decides whether a border surrounds the triggers.
 * @param style the look of the menubar, its triggers and its menus.
 * @param content declares the menus of the menubar with [MenubarScope.menu].
 * @since 1.0.0
 */
@Composable
public fun Menubar(
    modifier: Modifier = Modifier,
    variant: MenubarVariant = MenubarVariant.Default,
    style: MenubarStyle = menubarStyle(variant),
    content: MenubarScope.() -> Unit,
) {
    val menus = MenubarScopeImpl().apply(content).menus
    val keys = itemKeysOf(menus.map { menu -> menu.key })
    val controllers = rememberPerItem(keys) { MenuController() }
    val requesters = rememberPerItem(keys) { FocusRequester() }
    val places = remember { MenubarPlaces() }
    places.bind(keys = keys, menus = menus)
    controllers.forEachIndexed { index, controller -> controller.bind(menus[index].entries) }
    val show = { index: Int? ->
        index?.takeUnless { it == places.open }?.let { opening -> controllers[opening].reset() }
        places.open = index
    }
    val switch = { index: Int -> if (places.open != null && menus[index].isEnabled) show(index) }
    val bar = MenubarKeys(
        menus = menus,
        controllers = controllers,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        state = MenubarState(
            open = { places.open },
            focused = { places.focused },
            onOpen = show,
            onFocus = { index -> places.focused = index },
        ),
    )
    MenubarFocus(places = places, controllers = controllers, requesters = requesters)
    Row(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.height.scaledWithText())
                .surface(shape = style.shape, color = Color.Transparent, border = style.border)
                .padding(style.padding)
                .onFocusChanged { state -> controllers.forEach { menu -> menu.press.follow(state.hasFocus) } }
                .onPreviewKeyEvent(bar::handle)
                .pointerTracking(onMove = { point -> if (places.track(point)) places.pointed?.let(switch) }),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        menus.forEachIndexed { index, menu ->
            key(keys[index]) {
                MenubarItem(
                    menu = menu,
                    index = index,
                    places = places,
                    controller = controllers[index],
                    focusRequester = requesters[index],
                    style = style,
                    onOpen = show,
                    onSwitch = switch,
                )
            }
        }
    }
}

@Composable
private fun MenubarItem(
    menu: MenubarMenu,
    index: Int,
    places: MenubarPlaces,
    controller: MenuController,
    focusRequester: FocusRequester,
    style: MenubarStyle,
    onOpen: (Int?) -> Unit,
    onSwitch: (Int) -> Unit,
) {
    Box {
        MenubarTrigger(
            menu = menu,
            isOpen = places.open == index,
            focusRequester = focusRequester,
            style = style,
            onHover = { isOver ->
                places.point(index = index, isOver = isOver)
                if (isOver && places.pointed == index) onSwitch(index)
            },
            onFocus = { isFocused -> places.focus(index = index, isFocused = isFocused) },
            onClick = { onOpen(index.takeUnless { places.open == index }) },
        )
        MenubarContent(
            menu = menu,
            controller = controller,
            isOpen = places.open == index,
            style = style,
            onDismiss = { if (places.open == index && places.pointed != index) onOpen(null) },
            onCloseAll = { onOpen(null) },
        )
    }
}

@Composable
private fun MenubarFocus(places: MenubarPlaces, controllers: List<MenuController>, requesters: List<FocusRequester>) {
    val open = places.open?.takeIf { index -> controllers[index].openSub == null }
    val target = places.focused ?: open
    LaunchedEffect(target) { target?.let { index -> requesters.getOrNull(index)?.requestFocus() } }
}

@Composable
private fun MenubarContent(
    menu: MenubarMenu,
    controller: MenuController,
    isOpen: Boolean,
    style: MenubarStyle,
    onDismiss: () -> Unit,
    onCloseAll: () -> Unit,
) {
    val placement = Placement(
        align = Align.Start,
        sideOffset = style.sideOffset,
        alignOffset = style.alignOffset,
    )
    OverlayPopup(isOpen = isOpen, placement = placement, isFocusable = false, onDismiss = onDismiss) {
        MenuPanel(
            entries = menu.entries,
            controller = controller,
            minWidth = style.menuMinWidth,
            panelStyle = style.menu.panel,
            style = style.menu,
            onCloseAll = onCloseAll,
            isFocusRequested = false,
        )
    }
}

@Composable
private fun MenubarTrigger(
    menu: MenubarMenu,
    isOpen: Boolean,
    focusRequester: FocusRequester,
    style: MenubarStyle,
    onHover: (Boolean) -> Unit,
    onFocus: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    LaunchedEffect(isHovered) { onHover(isHovered) }
    val isActive = isOpen || isHovered || isFocusVisible
    val click = Modifier.pressableCursor(enabled = menu.isEnabled).focusAnchor().clickable(
        interactionSource = source,
        indication = null,
        enabled = menu.isEnabled,
        role = Role.Button,
        onClick = onClick,
    )
    val container = style.triggerActive.takeIf { isActive } ?: Color.Transparent
    Text(
        text = menu.label,
        modifier = Modifier
            .alpha(disabledAlphaOf(isDisabled = !menu.isEnabled, alpha = style.menu.disabledAlpha))
            .surface(shape = style.triggerShape, color = container)
            .focusRequester(focusRequester)
            .onFocusChanged { focus -> onFocus(focus.isFocused) }
            .hoverable(interactionSource = source, enabled = menu.isEnabled)
            .expandable(isExpanded = isOpen, enabled = menu.isEnabled) { onClick() }
            .then(click)
            .padding(horizontal = style.triggerHorizontalPadding, vertical = style.triggerVerticalPadding),
        style = style.triggerTextStyle,
    )
}
