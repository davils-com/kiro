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

package com.davils.kiro.ui.components.contextmenu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuPanel
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menu.MenuScopeImpl
import com.davils.kiro.ui.components.menu.rememberMenuCascade
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import kotlin.math.roundToInt

/**
 * Wraps content that opens a menu at the position of the pointer when it is pressed with the secondary button.
 *
 * The menu is built from [menu], opens to the end of the pointer and closes when one of its items closes it or when
 * it is dismissed.
 *
 * @param menu builds the entries of the menu.
 * @param modifier the modifier of the box that holds the content.
 * @param style the style of the menu, by default the context menu style of the theme.
 * @param content the content that opens the menu.
 * @since 1.0.0
 */
@Composable
public fun ContextMenu(
    menu: MenuScope.() -> Unit,
    modifier: Modifier = Modifier,
    style: ContextMenuStyle = contextMenuStyle(),
    content: @Composable () -> Unit,
) {
    val entries = MenuScopeImpl().apply(menu).entries
    var isOpen by remember { mutableStateOf(false) }
    var position by remember { mutableStateOf(Offset.Zero) }
    val cascade = rememberMenuCascade { isOpen = false }
    val open = { place: Offset ->
        position = place
        isOpen = true
    }
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val outer = LocalLongTouch.current
    val touch = remember(outer) { LongTouch(outer) }
    val name = ComponentTexts.contextMenu.open.text()
    val asked = {
        open(Offset.Zero)
        true
    }
    val ways = Modifier
        .semantics { onLongClick(label = name, action = asked) }
        .contextMenuKeys(onOpen = { focused -> open(cornerOf(focused = focused, isReversed = isReversed)) })
        .pointerInput(touch) { touch.detect(scope = this, onOpen = open) }
        .pointerInput(Unit) { awaitPointerEventScope { while (true) secondaryPress()?.let(open) } }
    Box(modifier = modifier.then(ways)) {
        CompositionLocalProvider(LocalLongTouch provides touch, content = content)
        val anchor = Modifier.align(AbsoluteAlignment.TopLeft)
        val placed = anchor.absoluteOffset { IntOffset(x = position.x.roundToInt(), y = position.y.roundToInt()) }
        Box(modifier = placed.size(0.dp)) {
            OverlayPopup(
                isOpen = isOpen,
                placement = Placement(side = Side.End, align = Align.Start, sideOffset = 0.dp),
                isFocusable = true,
                onDismiss = cascade::dismiss,
            ) {
                MenuPanel(
                    entries = entries,
                    controller = remember { MenuController() },
                    minWidth = style.minWidth,
                    panelStyle = style.menu.panel,
                    style = style.menu,
                    onCloseAll = { isOpen = false },
                    isFocusRequested = true,
                    cascade = cascade,
                )
            }
        }
    }
}

private fun cornerOf(focused: Rect, isReversed: Boolean): Offset =
    focused.bottomRight.takeIf { isReversed } ?: focused.bottomLeft

private suspend fun AwaitPointerEventScope.secondaryPress(): Offset? {
    val event = awaitPointerEvent()
    val isSecondary = event.type == PointerEventType.Press && event.buttons.isSecondaryPressed
    val isTaken = event.changes.any { change -> change.isConsumed }
    if (!isSecondary || isTaken) return null
    event.changes.forEach { change -> change.consume() }
    return event.changes.first().position
}
