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

package com.davils.kiro.ui.components.nativeselect

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.davils.kiro.ui.components.menu.HighlightAnnouncement
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuIdentity
import com.davils.kiro.ui.components.menu.MenuKeys
import com.davils.kiro.ui.components.menu.MenuRenewal
import com.davils.kiro.ui.components.menu.highlightedBy
import com.davils.kiro.ui.components.menu.intent.pointerTracking
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.AnchorPositionProvider
import com.davils.kiro.ui.components.primitive.overlay.LocalOverlayRoom
import com.davils.kiro.ui.components.primitive.overlay.OverlayRoom
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.within
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.layerInput
import com.davils.kiro.ui.core.layer.openLayer
import com.davils.kiro.ui.core.layout.naturalWidth
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

@Composable
internal fun <T> NativeSelectMenu(
    entries: List<NativeSelectEntry<T>>,
    selected: T?,
    minWidth: Dp,
    style: NativeSelectMenuStyle,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val room = remember { OverlayRoom() }
    val provider = rememberMenuPosition(offset = style.offset, padding = style.collisionPadding, room = room)
    val options = entries.filterIsInstance<NativeSelectEntry.Option<T>>()
    val controller = remember { MenuController().apply { place(options = options, selected = selected) } }
    controller.bind(
        options.map { option ->
            entryOf(option = option, isSelected = option.value == selected, onSelect = onSelect)
        },
    )
    HighlightAnnouncement(controller)
    MenuRenewal(controller)
    val _ = openLayer(isModal = false)
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() }
    val keys = MenuKeys(
        controller = controller,
        isReversed = false,
        onCloseAll = onDismiss,
        onCloseSelf = null,
        isLooping = false,
    )
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Box(
            modifier = Modifier
                .layerInput()
                .within(room)
                .widthIn(min = minWidth)
                .naturalWidth()
                .boxShadow(shape = style.shape, shadow = style.shadow)
                .surface(shape = style.shape, color = style.container, ring = style.ring)
                .pointerTracking(onMove = controller::track)
                .focusRequester(focus)
                .onFocusChanged { state -> controller.press.follow(state.isFocused) }
                .onKeyEvent(keys::handle)
                .focusable(),
        ) {
            ScrollArea {
                CompositionLocalProvider(LocalContentColor provides style.content, LocalOverlayRoom provides room) {
                    MenuOptions(entries = entries, selected = selected, controller = controller, style = style)
                }
            }
        }
    }
}

@Composable
private fun <T> MenuOptions(
    entries: List<NativeSelectEntry<T>>,
    selected: T?,
    controller: MenuController,
    style: NativeSelectMenuStyle,
) {
    val options = entries.filterIsInstance<NativeSelectEntry.Option<T>>()
    val places = entries.runningFold(0) { count, entry -> count + entry.options }
    Column(modifier = Modifier.padding(style.padding)) {
        entries.forEachIndexed { place, entry ->
            when (entry) {
                is NativeSelectEntry.Group -> {
                    Text(
                        text = entry.label,
                        modifier = Modifier.padding(style.groupPadding),
                        style = style.groupTextStyle,
                        color = style.groupColor,
                    )
                }

                is NativeSelectEntry.Option -> {
                    val index = places[place]
                    key(controller.keys[index]) {
                        MenuOption(
                            option = options[index],
                            index = index,
                            isSelected = entry.value == selected,
                            controller = controller,
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

private val NativeSelectEntry<*>.options: Int
    get() = when (this) {
        is NativeSelectEntry.Group -> 0
        is NativeSelectEntry.Option -> 1
    }

private fun <T> MenuController.place(options: List<NativeSelectEntry.Option<T>>, selected: T?) {
    bind(options.map { option -> entryOf(option = option, isSelected = option.value == selected, onSelect = {}) })
    startAt(indexOf(options, selected).takeIf { index -> index >= 0 })
}

private fun <T> entryOf(
    option: NativeSelectEntry.Option<T>,
    isSelected: Boolean,
    onSelect: (T) -> Unit,
): MenuEntry.Radio = MenuEntry.Radio(
    identity = MenuIdentity(group = null, value = option.value),
    label = option.label,
    isSelected = isSelected,
    onSelect = { onSelect(option.value) },
    isEnabled = option.isEnabled,
    isInset = false,
)

@Composable
private fun MenuOption(
    option: NativeSelectEntry.Option<*>,
    index: Int,
    isSelected: Boolean,
    controller: MenuController,
    style: NativeSelectMenuStyle,
) {
    val isHighlighted = controller.highlighted == index
    val content = contentOf(isHighlighted = isHighlighted, style = style)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(disabledAlphaOf(isDisabled = !option.isEnabled, alpha = style.disabledAlpha))
            .surface(shape = style.itemShape, color = highlightOf(isHighlighted = isHighlighted, style = style))
            .highlightedBy(controller = controller, index = index, isEnabled = option.isEnabled)
            .pressableCursor(enabled = option.isEnabled)
            .clickable(
                interactionSource = null,
                indication = null,
                enabled = option.isEnabled,
                role = Role.DropdownList,
                onClick = { controller.activate(index = index, onCloseAll = {}) },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = option.label,
            modifier = Modifier.padding(style.itemPadding),
            style = style.itemTextStyle,
            color = content,
            maxLines = 1,
        )
        if (isSelected) {
            CompositionLocalProvider(
                LocalIconStyle provides IconStyle(
                    size = style.check.size,
                    color = style.check.color.takeOrElse { content },
                ),
            ) {
                Icon(
                    icon = style.check.icon,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = style.check.endPadding),
                )
            }
        }
    }
}

@Composable
private fun rememberMenuPosition(offset: Dp, padding: Dp, room: OverlayRoom): AnchorPositionProvider {
    val density = LocalDensity.current
    val side = with(density) { offset.roundToPx() }
    val edge = with(density) { padding.roundToPx() }
    return remember(key1 = side, key2 = edge, key3 = room) {
        AnchorPositionProvider(
            side = Side.Bottom,
            align = Align.Center,
            sideOffset = side,
            alignOffset = 0,
            padding = edge,
            onRoom = { height -> room.height = height },
        )
    }
}

private fun highlightOf(isHighlighted: Boolean, style: NativeSelectMenuStyle): Color {
    if (isHighlighted) return style.highlight
    return Color.Transparent
}

private fun contentOf(isHighlighted: Boolean, style: NativeSelectMenuStyle): Color {
    if (isHighlighted) return style.highlightContent
    return style.content
}
