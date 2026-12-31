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

package com.davils.kiro.ui.components.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.menu.intent.PanelCoordinates
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.LocalOverlayRoom
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.hoverTracking
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.overlay.within
import com.davils.kiro.ui.components.primitive.roving.RovingMove
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.layout.fittingConstraints
import com.davils.kiro.ui.core.layout.naturalWidth
import kotlinx.coroutines.delay

@Composable
internal fun MenuPanel(
    entries: List<MenuEntry>,
    controller: MenuController,
    minWidth: Dp,
    panelStyle: PanelStyle,
    style: MenuStyle,
    onCloseAll: () -> Unit,
    isFocusRequested: Boolean,
    nesting: MenuNesting = MenuNesting(),
) {
    MenuPanelBody(
        entries = entries,
        controller = controller,
        minWidth = minWidth,
        panelStyle = panelStyle,
        style = style,
        isFocusRequested = isFocusRequested,
        nesting = nesting,
        links = linksOf(shared = rememberMenuCascade(onCloseAll), nesting = nesting, onCloseAll = onCloseAll),
    )
}

@Composable
internal fun MenuPanel(
    entries: List<MenuEntry>,
    controller: MenuController,
    minWidth: Dp,
    panelStyle: PanelStyle,
    style: MenuStyle,
    onCloseAll: () -> Unit,
    isFocusRequested: Boolean,
    cascade: MenuCascade,
) {
    val nesting = MenuNesting()
    MenuPanelBody(
        entries = entries,
        controller = controller,
        minWidth = minWidth,
        panelStyle = panelStyle,
        style = style,
        isFocusRequested = isFocusRequested,
        nesting = nesting,
        links = linksOf(shared = cascade, nesting = nesting, onCloseAll = onCloseAll),
    )
}

private fun linksOf(shared: MenuCascade, nesting: MenuNesting, onCloseAll: () -> Unit): MenuPanelLinks {
    val closeAll = shared::dismiss.takeIf { nesting.chain == null } ?: onCloseAll
    return MenuPanelLinks(chain = nesting.chain ?: shared.chain, closeAll = closeAll)
}

@Composable
private fun MenuPanelBody(
    entries: List<MenuEntry>,
    controller: MenuController,
    minWidth: Dp,
    panelStyle: PanelStyle,
    style: MenuStyle,
    isFocusRequested: Boolean,
    nesting: MenuNesting,
    links: MenuPanelLinks,
) {
    val closeAll = links.closeAll
    val focus = remember { FocusRequester() }
    controller.bind(entries)
    val isOpenSub = controller.openSub != null
    LaunchedEffect(key1 = isOpenSub, key2 = isFocusRequested) {
        if (isFocusRequested && !isOpenSub) focus.requestFocus()
    }
    SubMenuTimers(controller = controller, style = style)
    HighlightAnnouncement(controller)
    MenuRenewal(controller)
    val coordinates = remember { PanelCoordinates() }
    val keys = MenuKeys(
        controller = controller,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        onCloseAll = closeAll,
        onCloseSelf = nesting.onCloseSelf,
    )
    ChainRegistration(chain = links.chain, depth = nesting.depth, controller = controller)
    val hovering = nesting.onHover?.let { onHover -> Modifier.hoverTracking(onHover = onHover) } ?: Modifier
    val inner = nesting.copy(chain = links.chain, edge = panelStyle.padding + panelStyle.ring.width)
    val positioned = Modifier.onGloballyPositioned { layout ->
        coordinates.layout = layout
        nesting.onBounds(layout.boundsInWindow())
    }
    val tracking = Modifier.pointerTracking(coordinates = coordinates, onMove = controller::track)
    CompositionLocalProvider(LocalContentColor provides panelStyle.content) {
        Box(
            modifier = Modifier
                .within(LocalOverlayRoom.current)
                .widthIn(min = minWidth)
                .naturalWidth()
                .then(positioned)
                .then(tracking)
                .then(hovering)
                .panel(panelStyle)
                .focusRequester(focus)
                .onFocusChanged { state -> if (isFocusRequested) controller.press.follow(state.isFocused) }
                .onKeyEvent(keys::handle)
                .focusable(),
        ) {
            ScrollArea {
                Column {
                    entries.forEachIndexed { index, entry ->
                        key(controller.keys[index]) {
                            MenuEntryView(
                                index = index,
                                entry = entry,
                                controller = controller,
                                style = style,
                                onCloseAll = closeAll,
                                nesting = inner,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubMenuTimers(controller: MenuController, style: MenuStyle) {
    val wanted = controller.wantedSub
    LaunchedEffect(wanted) {
        delay(style.subOpenDelay.takeIf { wanted != null } ?: style.subCloseDelay)
        controller.settle()
    }
    val deferred = controller.deferred
    LaunchedEffect(deferred) {
        delay(style.subCloseDelay)
        controller.release()
    }
}

@Composable
private fun ChainRegistration(chain: MenuChain, depth: Int, controller: MenuController) {
    DisposableEffect(chain, controller, depth) {
        chain.register(depth = depth, controller = controller)
        onDispose { chain.unregister(depth = depth, controller = controller) }
    }
}

@Composable
private fun MenuEntryView(
    index: Int,
    entry: MenuEntry,
    controller: MenuController,
    style: MenuStyle,
    onCloseAll: () -> Unit,
    nesting: MenuNesting,
) {
    when (entry) {
        is MenuEntry.Label -> {
            Text(
                text = entry.text,
                modifier = Modifier.padding(
                    start = style.insetPadding.takeIf { entry.isInset } ?: style.itemHorizontalPadding,
                    end = style.itemHorizontalPadding,
                    top = style.itemVerticalPadding,
                    bottom = style.itemVerticalPadding,
                ),
                style = style.labelStyle,
                color = style.labelColor,
            )
        }

        MenuEntry.Separator -> {
            Box(
                modifier = Modifier
                    .bleed(style.panel.padding)
                    .padding(vertical = style.separatorSpacing)
                    .height(style.separatorThickness)
                    .background(style.separatorColor),
            )
        }

        is MenuEntry.Interactive -> {
            Box {
                MenuRow(
                    entry = entry,
                    index = index,
                    controller = controller,
                    style = style,
                    onCloseAll = onCloseAll,
                )
                if (entry is MenuEntry.Sub) {
                    SubPopup(
                        sub = entry,
                        isOpen = controller.openSub == index,
                        controller = controller,
                        style = style,
                        onCloseAll = onCloseAll,
                        nesting = nesting,
                    )
                }
            }
        }
    }
}

@Composable
private fun SubPopup(
    sub: MenuEntry.Sub,
    isOpen: Boolean,
    controller: MenuController,
    style: MenuStyle,
    onCloseAll: () -> Unit,
    nesting: MenuNesting,
) {
    OverlayPopup(
        isOpen = isOpen,
        placement = Placement(
            side = Side.End,
            align = Align.Start,
            sideOffset = nesting.edge,
            alignOffset = -style.subPanel.padding,
        ),
        isFocusable = nesting.isSubFocusable,
        onDismiss = controller::fold,
        isOutsideShared = true,
    ) {
        MenuPanel(
            entries = sub.entries,
            controller = remember { startedOf(entries = sub.entries, isEntered = controller.isEntered) },
            minWidth = style.subMinWidth,
            panelStyle = style.subPanel,
            style = style,
            onCloseAll = onCloseAll,
            isFocusRequested = nesting.isSubFocusable,
            nesting = nesting.copy(
                onCloseSelf = controller::fold,
                onBounds = { bounds -> controller.pointer.subBounds = bounds },
                depth = nesting.depth + 1,
            ),
        )
    }
}

private fun startedOf(entries: List<MenuEntry>, isEntered: Boolean): MenuController {
    val controller = MenuController()
    if (!isEntered) return controller
    controller.bind(entries)
    controller.startAt(highlightAfter(entries = entries, current = null, move = RovingMove.First))
    return controller
}

private fun Modifier.bleed(amount: Dp): Modifier = layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val placeable = measurable.measure(widened(constraints = constraints, extra = extra))
    layout(
        width = widthOf(constraints = constraints, measured = placeable.width),
        height = placeable.height,
    ) { placeable.place(x = -extra / 2, y = 0) }
}.fillMaxWidth()

private fun widened(constraints: Constraints, extra: Int): Constraints {
    if (!constraints.hasBoundedWidth) return constraints
    return fittingConstraints(
        minWidth = constraints.minWidth + extra,
        maxWidth = constraints.maxWidth + extra,
        minHeight = constraints.minHeight,
        maxHeight = constraints.maxHeight,
    )
}

private fun widthOf(constraints: Constraints, measured: Int): Int {
    if (!constraints.hasBoundedWidth) return measured
    return constraints.maxWidth
}
