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

package com.davils.kiro.ui.components.autocomplete

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.command.search.SearchList
import com.davils.kiro.ui.components.command.search.SearchLook
import com.davils.kiro.ui.components.command.search.SearchSection
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonStyleKey
import com.davils.kiro.ui.components.inputgroup.InputGroupLayout
import com.davils.kiro.ui.components.inputgroup.InputGroupStyleKey
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuIdentity
import com.davils.kiro.ui.components.menu.MenuKeys
import com.davils.kiro.ui.components.menu.MenuStyleKey
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.layout.naturalWidth
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val OFFSET_STEPS: Float = 1.5f
private const val LIST_STEPS: Float = 60f
private const val EMPTY_STEPS: Float = 4f

private val openKeys: Set<Key> = setOf(Key.DirectionDown, Key.DirectionUp)

/**
 * A field for a free text that offers suggestions for what is typed, such as a city or the name of a tag.
 *
 * The text is always the value: a suggestion only fills it in, and a text that matches none is kept as it is. Typing
 * shows the suggestions that match in a panel below the field, and the arrow keys down and up show them as well. The
 * arrow keys move a highlight through them, which is announced, Enter fills the field with the highlighted one and
 * Escape closes the panel and keeps the text. The focus stays in the field all the time. For a choice from a fixed set
 * of items use a combobox.
 *
 * @param value the text of the field.
 * @param onValueChange called with the new text when it is typed, emptied or filled in from a suggestion.
 * @param suggestions the texts the field offers; each is offered once.
 * @param modifier the modifier of the field.
 * @param options the placeholder, the text for no match, the filter and whether the first match is highlighted and the
 * field can be emptied with a button.
 * @param enabled whether the text can be edited.
 * @param isInvalid whether the field shows the invalid state.
 * @param style the look and the texts of the field and of its suggestions.
 * @since 1.0.0
 */
@Composable
public fun Autocomplete(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    modifier: Modifier = Modifier,
    options: AutocompleteOptions = AutocompleteOptions(),
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    style: AutocompleteStyle = autocompleteStyle(),
) {
    var isOpen by remember { mutableStateOf(false) }
    var anchorWidth by remember { mutableIntStateOf(0) }
    val controller = remember { MenuController() }
    val finder = remember { SuggestionSearch(controller = controller, text = value) }
    finder.text = value
    val offered = remember(suggestions, options.filter) { SuggestionList(suggestions, options.filter) }
    val search = {
        finder.offer(
            suggestions = offered,
            options = options,
            isOpen = isOpen && enabled,
            onPick = onValueChange,
        )
    }
    val offer = search()
    val isShown = offer.isShown
    val close = { isOpen = false }
    val menuKeys = MenuKeys(
        controller = controller,
        isReversed = false,
        onCloseAll = close,
        onCloseSelf = null,
        isTextInput = true,
    )
    val keys = Modifier.onPreviewKeyEvent { event ->
        enabled && handled(event = event, isShown = search().isShown, keys = menuKeys) { open -> isOpen = open }
    }
    Box(
        modifier = modifier
            .onSizeChanged { size -> anchorWidth = size.width }
            .expandable(isExpanded = isShown, enabled = enabled) { open -> isOpen = open },
    ) {
        AutocompleteField(
            value = value,
            onValueChange = { typed ->
                finder.text = typed
                isOpen = true
                onValueChange(typed)
            },
            modifier = keys.onFocusChanged { state ->
                controller.press.follow(state.hasFocus)
                if (!state.hasFocus) isOpen = false
            },
            options = options,
            control = EntryControl(isEnabled = enabled, isInvalid = isInvalid),
            style = style,
            onClear = { onValueChange("") },
        )
        SuggestionPopup(
            offer = offer,
            controller = controller,
            minWidth = with(LocalDensity.current) { anchorWidth.toDp() },
            emptyText = options.emptyText.orEmpty(),
            style = style,
            onClose = close,
        )
    }
}

@Composable
private fun SuggestionPopup(
    offer: Offer,
    controller: MenuController,
    minWidth: Dp,
    emptyText: String,
    style: AutocompleteStyle,
    onClose: () -> Unit,
) {
    OverlayPopup(
        isOpen = offer.isShown,
        placement = Placement(align = Align.Start, sideOffset = style.sideOffset),
        isFocusable = false,
        onDismiss = onClose,
    ) {
        SuggestionPanel(
            entries = offer.entries,
            controller = controller,
            minWidth = minWidth,
            emptyText = emptyText,
            style = style,
            onClose = onClose,
        )
    }
}

@Composable
private fun AutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    options: AutocompleteOptions,
    control: EntryControl,
    style: AutocompleteStyle,
    onClear: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    InputGroupLayout(
        modifier = modifier,
        enabled = control.isEnabled,
        isInvalid = control.isInvalid,
        style = style.group,
        focus = focus,
    ) {
        input(value = value, onValueChange = onValueChange, placeholder = options.placeholder)
        if (options.isClearable && value.isNotEmpty()) {
            addon(align = InputGroupAlign.InlineEnd) {
                AutocompleteClear(enabled = control.isEnabled, style = style) {
                    onClear()
                    focus.requestFocus()
                }
            }
        }
    }
}

@Composable
private fun AutocompleteClear(enabled: Boolean, style: AutocompleteStyle, onClick: () -> Unit) {
    InputGroupButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = style.clearLabel },
        size = InputGroupButtonSize.IconXs,
        enabled = enabled,
        style = style.clearButton,
    ) {
        Icon(icon = style.clearIcon, placement = IconPlacement.Inline)
    }
}

@Composable
private fun SuggestionPanel(
    entries: List<MenuEntry.Interactive>,
    controller: MenuController,
    minWidth: Dp,
    emptyText: String,
    style: AutocompleteStyle,
    onClose: () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides style.menu.panel.content) {
        Column(modifier = Modifier.widthIn(min = minWidth).naturalWidth().panel(style.menu.panel)) {
            SearchList(
                sections = listOf(SearchSection.Group(heading = null, entries = entries)),
                controller = controller,
                emptyText = emptyText,
                look = lookOf(style),
                onCloseAll = onClose,
            )
        }
    }
}

private fun handled(event: KeyEvent, isShown: Boolean, keys: MenuKeys, onOpenChange: (Boolean) -> Unit): Boolean {
    val isDown = event.type == KeyEventType.KeyDown
    val isOpening = isDown && !isShown && event.key in openKeys
    val isClosing = isDown && isShown && event.key == Key.Escape
    if (isOpening || isClosing) {
        onOpenChange(isOpening)
        return true
    }
    return (isShown || !isDown) && keys.handle(event)
}

internal fun entryOf(suggestion: String, onPick: () -> Unit): MenuEntry.Interactive = MenuEntry.Action(
    identity = MenuIdentity(group = null, value = suggestion),
    label = suggestion,
    onClick = onPick,
    isEnabled = true,
    icon = null,
    shortcut = null,
    isDestructive = false,
    isInset = false,
)

private fun lookOf(style: AutocompleteStyle): SearchLook = SearchLook(
    item = style.menu,
    listMaxHeight = style.listMaxHeight,
    groupPadding = Dp.Hairline,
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

internal fun defaultAutocompleteStyle(theme: Theme): AutocompleteStyle {
    val groups = theme.components.resolve(InputGroupStyleKey, theme)
    val buttons = theme.components.resolve(InputGroupButtonStyleKey, theme)
    val menus = theme.components.resolve(MenuStyleKey, theme)
    return AutocompleteStyle(
        group = groups.resolve(theme),
        clearButton = buttons.resolve(theme, ButtonVariant.Ghost, InputGroupButtonSize.IconXs),
        clearIcon = Lucide.X,
        clearLabel = ComponentTexts.autocomplete.clear.text(theme.formats),
        menu = menus.resolve(theme),
        sideOffset = theme.spacing(OFFSET_STEPS),
        listMaxHeight = theme.spacing(LIST_STEPS),
        emptyTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        emptyColor = theme.colors.content.subtle,
        emptyPadding = theme.spacing(EMPTY_STEPS),
    )
}
