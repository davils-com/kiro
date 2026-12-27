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

package com.davils.kiro.ui.components.combobox

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.command.search.SearchField
import com.davils.kiro.ui.components.command.search.SearchList
import com.davils.kiro.ui.components.command.search.SearchLook
import com.davils.kiro.ui.components.command.search.SearchSection
import com.davils.kiro.ui.components.command.search.ranked
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.field.isWrongInField
import com.davils.kiro.ui.components.menu.HighlightKeeper
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuIdentity
import com.davils.kiro.ui.components.menu.MenuKeys
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.overlay.rememberOpening
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.layout.naturalWidth
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

private val openKeys: Set<Key> = setOf(Key.DirectionDown, Key.DirectionUp)

/**
 * A field that picks one of [items] from a menu with a search field, which ranks the items by how well their labels
 * match the typed query.
 *
 * The trigger is as wide as its text, at least the minimum width of the style, or as wide as [modifier] makes it.
 * Clicking the trigger, or pressing the arrow keys, Enter or Space on it, opens the menu below it. The menu is at
 * least as wide as the trigger and closes when an item is picked or when it is dismissed.
 *
 * @param T the type of the items.
 * @param items the items to pick from.
 * @param selected the picked item, or `null` while none is picked.
 * @param onSelectedChange called with the item the user picks.
 * @param label returns the text that shows an item and that the search matches.
 * @param modifier the modifier of the combobox.
 * @param options the texts of the combobox and whether its value is wrong.
 * @param enabled whether the combobox can be opened and focused.
 * @param style the style of the combobox, by default the style of the theme; [comboboxStyle] takes the size of the
 * trigger.
 * @since 1.0.0
 */
@Composable
public fun <T> Combobox(
    items: List<T>,
    selected: T?,
    onSelectedChange: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    options: ComboboxOptions = ComboboxOptions(),
    enabled: Boolean = true,
    style: ComboboxStyle = comboboxStyle(),
) {
    var isOpen by rememberOpening(isEnabled = enabled)
    var anchorWidth by remember { mutableIntStateOf(0) }
    val keys = Modifier.onKeyEvent { event ->
        val isOpening = enabled && !isOpen && event.type == KeyEventType.KeyDown && event.key in openKeys
        if (isOpening) isOpen = true
        isOpening
    }
    Box(
        modifier = modifier.onSizeChanged { measured -> anchorWidth = measured.width },
        propagateMinConstraints = true,
    ) {
        ComboboxTrigger(
            text = selected?.let(label),
            placeholder = options.placeholder ?: ComponentTexts.combobox.placeholder.text(),
            isOpen = isOpen,
            enabled = enabled,
            isInvalid = options.isInvalid,
            style = style,
            modifier = keys,
        ) { isOpen = !isOpen }
        OverlayPopup(
            isOpen = isOpen,
            placement = Placement(align = Align.Start, sideOffset = style.sideOffset),
            isFocusable = true,
            onDismiss = { isOpen = false },
        ) {
            ComboboxPanel(
                items = items,
                selected = selected,
                label = label,
                width = with(LocalDensity.current) { anchorWidth.toDp() },
                texts = ComboboxTexts(
                    search = style.searchPlaceholder,
                    empty = options.emptyText ?: ComponentTexts.combobox.empty.text(),
                ),
                style = style,
                onPick = { item -> if (enabled) onSelectedChange(item) },
            ) { isOpen = false }
        }
    }
}

@Composable
private fun ComboboxTrigger(
    text: String?,
    placeholder: String,
    isOpen: Boolean,
    enabled: Boolean,
    isInvalid: Boolean,
    style: ComboboxStyle,
    modifier: Modifier,
    onToggle: () -> Unit,
) {
    val trigger = style.trigger
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(
        isDisabled = !enabled,
        isExpanded = isOpen,
        isInvalid = isWrongInField(isInvalid),
    )
    val colors = trigger.colors.animate(state = state, animation = trigger.colorAnimation)
    val face = Modifier.surface(
        shape = trigger.shape,
        color = colors.container,
        border = Border(width = trigger.borderWidth, color = colors.border),
        ring = Border(width = trigger.ringWidth, color = colors.ring),
    )
    val press = Modifier.pressableCursor(enabled = enabled).focusAnchor().clickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        role = Role.DropdownList,
        onClick = onToggle,
    )
    Row(
        modifier = Modifier
            .alpha(disabledAlphaOf(isDisabled = !enabled, alpha = trigger.disabledAlpha))
            .widthIn(min = style.minWidth.scaledWithText())
            .heightIn(min = trigger.height.scaledWithText())
            .then(face)
            .hoverable(interactionSource = source, enabled = enabled)
            .fieldControl(value = text ?: placeholder, isInvalid = isInvalid)
            .expandable(isExpanded = isOpen, enabled = enabled) { onToggle() }
            .then(press)
            .then(modifier)
            .padding(start = trigger.startPadding, end = trigger.endPadding),
        horizontalArrangement = Arrangement.spacedBy(trigger.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TriggerValue(text = text, placeholder = placeholder, content = colors.content, style = style)
    }
}

@Composable
private fun RowScope.TriggerValue(text: String?, placeholder: String, content: Color, style: ComboboxStyle) {
    val trigger = style.trigger
    Text(
        text = text ?: placeholder,
        modifier = Modifier.weight(1f),
        style = trigger.textStyle,
        color = trigger.placeholderColor.takeIf { text == null } ?: content,
        maxLines = 1.linesScaledWithText(),
    )
    CompositionLocalProvider(
        LocalIconStyle provides IconStyle(size = trigger.iconSize, color = trigger.iconColor),
    ) {
        Icon(icon = style.triggerIcon, contentDescription = null)
    }
}

@Composable
private fun <T> ComboboxPanel(
    items: List<T>,
    selected: T?,
    label: (T) -> String,
    width: Dp,
    texts: ComboboxTexts,
    style: ComboboxStyle,
    onPick: (T) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val controller = remember { MenuController() }
    val keeper = remember { HighlightKeeper(controller) }
    val entryOf = { item: T ->
        optionOf(item = item, isSelected = item == selected, label = label, onPick = onPick)
    }
    val follow = {
        val shown = ranked(items = items, query = query) { item -> listOf(label(item)) }
        keeper.follow(
            entries = shown.map(entryOf),
            subject = query,
            start = initialHighlight(shown = shown, selected = selected, query = query),
        )
    }
    follow()
    val entries = controller.entries.filterIsInstance<MenuEntry.Interactive>()
    LaunchedEffect(Unit) { focus.requestFocus() }
    val keys = MenuKeys(
        controller = controller,
        isReversed = false,
        onCloseAll = onClose,
        onCloseSelf = null,
        isTextInput = true,
    )
    val handled = { event: KeyEvent ->
        follow()
        keys.handle(event)
    }
    CompositionLocalProvider(LocalContentColor provides style.menu.panel.content) {
        Column(
            modifier = Modifier
                .widthIn(min = maxOf(a = width, b = style.minWidth))
                .naturalWidth()
                .panel(style.menu.panel)
                .onPreviewKeyEvent(handled),
            verticalArrangement = Arrangement.spacedBy(style.gap),
        ) {
            SearchField(
                query = query,
                onQueryChange = { typed -> query = typed },
                placeholder = texts.search,
                focus = focus,
                style = style.search,
                icon = style.searchIcon,
                iconAlpha = style.searchIconAlpha,
            )
            SearchList(
                sections = listOf(SearchSection.Group(heading = null, entries = entries)),
                controller = controller,
                emptyText = texts.empty,
                look = lookOf(style),
                onCloseAll = onClose,
            )
        }
    }
}

private fun <T> initialHighlight(shown: List<T>, selected: T?, query: String): Int? {
    if (shown.isEmpty()) return null
    val current = shown.indexOf(selected).takeIf { it >= 0 && query.isBlank() }
    return current ?: 0
}

private fun <T> optionOf(
    item: T,
    isSelected: Boolean,
    label: (T) -> String,
    onPick: (T) -> Unit,
): MenuEntry.Interactive = MenuEntry.Radio(
    identity = MenuIdentity(group = null, value = item),
    label = label(item),
    isSelected = isSelected,
    onSelect = { onPick(item) },
    isEnabled = true,
    isInset = false,
    isClosing = true,
)

private fun lookOf(style: ComboboxStyle): SearchLook = SearchLook(
    item = style.menu,
    listMaxHeight = style.listMaxHeight,
    groupPadding = 0.dp,
    headingStyle = style.menu.labelStyle,
    headingColor = style.menu.labelColor,
    headingHorizontalPadding = style.menu.itemHorizontalPadding,
    headingVerticalPadding = style.menu.itemVerticalPadding,
    emptyStyle = style.emptyTextStyle,
    emptyColor = style.emptyColor,
    emptyPadding = style.emptyPadding,
    separatorColor = style.menu.separatorColor,
    separatorThickness = style.menu.separatorThickness,
)
