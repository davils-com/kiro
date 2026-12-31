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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuPanel
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarState
import com.davils.kiro.ui.components.menubar.MenubarStyle
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.item.rememberPerItem
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.scaledWithText

@Composable
internal fun MenubarRow(
    menus: MenubarMenus,
    state: MenubarState,
    options: MenubarOptions,
    style: MenubarStyle,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keys = itemKeysOf(menus.shown.map { menu -> menu.key })
    val places = remember { MenubarPlaces() }
    places.bind(keys = keys, menus = menus.shown)
    val requesters = rememberPerItem(keys) { FocusRequester() }
    val controllers = rememberPerItem(keys) { MenuController() }
    controllers.forEachIndexed { index, controller -> controller.bind(menus.shown[index].entries) }
    val bar = MenubarNavigator(
        menus = menus,
        controllers = controllers,
        places = places,
        requesters = requesters,
        state = state,
        options = options,
        onLeave = onLeave,
    )
    MenubarConnection(bar = bar, state = state, places = places)
    MenubarFocus(places = places, controllers = controllers, requesters = requesters)
    val input = MenubarKeys(bar = bar, isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl)
    Row(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.height.scaledWithText())
                .surface(shape = style.shape, color = Color.Transparent, border = style.border)
                .padding(style.padding)
                .onFocusChanged { focus -> controllers.forEach { menu -> menu.press.follow(focus.hasFocus) } }
                .onPreviewKeyEvent(input::handle)
                .pointerTracking(onMove = { point -> if (places.track(point)) places.pointed?.let(bar::switchTo) }),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Items(keys = keys, bar = bar, places = places, requesters = requesters, state = state, style = style)
    }
}

@Composable
private fun Items(
    keys: List<ItemKey>,
    bar: MenubarNavigator,
    places: MenubarPlaces,
    requesters: List<FocusRequester>,
    state: MenubarState,
    style: MenubarStyle,
) {
    bar.menus.shown.forEachIndexed { index, menu ->
        key(keys[index]) {
            val isOpen = places.open == index
            Box {
                MenubarTrigger(
                    menu = menu,
                    look = TriggerLook(
                        isOpen = isOpen,
                        isLetterShown = state.areLettersShown,
                        isHoverShown = places.isHoverShown,
                    ),
                    focusRequester = requesters[index],
                    style = style,
                    onHover = { isOver ->
                        places.point(index = index, isOver = isOver)
                        if (isOver && places.pointed == index) bar.switchTo(index)
                    },
                    onFocus = { isFocused -> places.focus(index = index, isFocused = isFocused) },
                    onClick = { bar.toggle(index) },
                )
                MenubarContent(
                    menu = menu,
                    controller = bar.controllers[index],
                    isOpen = isOpen,
                    style = style,
                    onDismiss = { if (places.open == index && places.pointed != index) bar.leave() },
                    onCloseAll = bar::leave,
                )
            }
        }
    }
}

@Composable
private fun MenubarConnection(bar: MenubarNavigator, state: MenubarState, places: MenubarPlaces) {
    SideEffect { state.controls = bar }
    DisposableEffect(state) {
        onDispose {
            state.controls = null
            state.isActive = false
        }
    }
    val isIdle = places.open == null && places.focused == null
    LaunchedEffect(isIdle) { if (isIdle) state.isActive = false }
    val isWindowFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isWindowFocused) { if (!isWindowFocused) state.rest() }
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
