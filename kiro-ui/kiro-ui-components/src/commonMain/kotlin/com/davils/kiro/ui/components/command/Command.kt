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

package com.davils.kiro.ui.components.command

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.command.search.SearchField
import com.davils.kiro.ui.components.command.search.SearchList
import com.davils.kiro.ui.components.command.search.SearchLook
import com.davils.kiro.ui.components.command.search.SearchSection
import com.davils.kiro.ui.components.command.search.entriesOf
import com.davils.kiro.ui.components.menu.HighlightKeeper
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuKeys
import com.davils.kiro.ui.components.menu.highlightAfter
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.roving.RovingMove
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.tabs.TabsVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.translation.text

/**
 * Shows a command menu: a search field above a list of commands in groups, which the query filters and ranks.
 *
 * The arrow keys move the highlight and Enter runs the highlighted command. An item declared with
 * [CommandGroupScope.page] opens a page of its own; Backspace in an empty field or Escape goes back. With two or more
 * tabs the menu shows them above the list, and Tab and Shift+Tab switch between them.
 *
 * @param modifier the modifier of the menu.
 * @param state the query, the selected tab and the open pages of the menu.
 * @param placeholder the text the empty search field shows, unless the selected tab has a placeholder of its own.
 * @param emptyText the text shown when no command matches the query.
 * @param style the style of the menu.
 * @param content declares the tabs, groups and separators of the menu.
 * @since 1.0.0
 */
@Composable
public fun Command(
    modifier: Modifier = Modifier,
    state: CommandState = rememberCommandState(),
    placeholder: String = ComponentTexts.command.placeholder.text(),
    emptyText: String = ComponentTexts.command.empty.text(),
    style: CommandStyle = commandStyle(),
    content: CommandScope.() -> Unit,
) {
    CommandLayout(
        modifier = modifier,
        state = state,
        texts = CommandTexts(placeholder = placeholder, empty = emptyText),
        panel = style.panel,
        style = style,
        focus = remember { FocusRequester() },
        onClose = {},
        content = content,
    )
}

@Composable
internal fun CommandLayout(
    modifier: Modifier,
    state: CommandState,
    texts: CommandTexts,
    panel: PanelStyle,
    style: CommandStyle,
    focus: FocusRequester,
    onClose: () -> Unit,
    content: CommandScope.() -> Unit,
) {
    val scope = CommandScopeImpl().apply(content)
    val tabs = scope.tabs
    val tab = tabs.getOrNull(state.tab)
    val controller = remember { MenuController() }
    val keeper = remember { HighlightKeeper(controller) }
    val search = {
        searchSectionsOf(visibleSections(sections = sectionsOf(scope = scope, state = state), query = state.query))
    }
    val follow = { found: List<SearchSection> ->
        val entries = entriesOf(found)
        keeper.follow(
            entries = entries,
            subject = listOf(state.query, state.pages, state.tab),
            start = highlightAfter(entries = entries, current = null, move = RovingMove.First),
        )
    }
    val sections = search()
    follow(sections)
    LaunchedEffect(controller.openSub) { openPage(controller = controller, state = state) }
    val menuKeys = MenuKeys(
        controller = controller,
        isReversed = false,
        onCloseAll = onClose,
        onCloseSelf = null,
        isTextInput = true,
    )
    val keys = CommandKeys(state = state, tabCount = tabs.size, menu = menuKeys)
    CompositionLocalProvider(LocalContentColor provides panel.content) {
        Column(
            modifier = modifier.panel(panel).handledBy(keys = keys, controller = controller) { follow(search()) },
            verticalArrangement = Arrangement.spacedBy(style.gap),
        ) {
            SearchField(
                query = state.query,
                onQueryChange = { typed -> state.query = typed },
                placeholder = tab?.placeholder ?: texts.placeholder,
                focus = focus,
                style = style.input,
                icon = style.searchIcon,
                iconAlpha = style.searchIconAlpha,
                leading = pathOf(state = state, style = style),
            )
            CommandTabs(tabs = tabs, selected = state.tab, style = style) { index ->
                state.select(index)
                focus.requestFocus()
            }
            SearchList(
                sections = sections,
                controller = controller,
                emptyText = texts.empty,
                look = lookOf(style),
                onCloseAll = onClose,
            )
        }
    }
}

@Composable
private fun CommandTabs(tabs: List<CommandTab>, selected: Int, style: CommandStyle, onSelect: (Int) -> Unit) {
    if (tabs.size < 2) return
    Tabs(selected = selected, onSelectedChange = onSelect, variant = TabsVariant.Line, style = style.tabs) {
        tabs.forEachIndexed { index, tab ->
            tab(value = index) {
                tab.icon?.let { icon -> Icon(icon = icon, placement = IconPlacement.Leading) }
                Text(tab.label.ifEmpty { ComponentTexts.command.all.text() })
            }
        }
    }
}

private fun pathOf(state: CommandState, style: CommandStyle): (@Composable () -> Unit)? {
    if (state.path.isEmpty()) return null
    val path = state.path.joinToString(separator = " / ", postfix = " /")
    return { Text(text = path, style = style.pathStyle, color = style.pathColor, maxLines = 1) }
}

private fun sectionsOf(scope: CommandScopeImpl, state: CommandState): List<CommandSection> {
    val tab = scope.tabs.getOrNull(state.tab)
    return pageOf(sections = tab?.sections ?: scope.sections, pages = state.pages)
}

private fun Modifier.handledBy(keys: CommandKeys, controller: MenuController, onKey: () -> Unit): Modifier = this
    .onFocusChanged { held -> controller.press.follow(held.hasFocus) }
    .onPreviewKeyEvent { event ->
        onKey()
        keys.handle(event)
    }

private fun openPage(controller: MenuController, state: CommandState) {
    val index = controller.openSub ?: return
    val page = controller.entries[index] as? MenuEntry.Sub
    page?.let { opened -> state.open(CommandPage(label = opened.label, identity = controller.keys[index])) }
    controller.close()
}

private fun searchSectionsOf(sections: List<CommandSection>): List<SearchSection> = sections.map { section ->
    when (section) {
        CommandSection.Separator -> {
            SearchSection.Separator
        }

        is CommandSection.Group -> {
            SearchSection.Group(
                heading = section.heading,
                entries = section.items.map { item -> entryOf(item = item, heading = section.heading) },
            )
        }
    }
}

private fun entryOf(item: CommandItem, heading: String?): MenuEntry.Interactive {
    val identity = identityOf(item = item, heading = heading)
    if (item.page != null) {
        return MenuEntry.Sub(
            identity = identity,
            label = item.label,
            icon = item.icon,
            isEnabled = item.isEnabled,
            isInset = false,
            entries = emptyList(),
        )
    }
    return MenuEntry.Action(
        identity = identity,
        label = item.label,
        onClick = item.onSelect,
        isEnabled = item.isEnabled,
        icon = item.icon,
        shortcut = item.shortcut ?: item.detail,
        isDestructive = false,
        isInset = false,
    )
}

private fun lookOf(style: CommandStyle): SearchLook = SearchLook(
    item = style.item,
    listMaxHeight = style.listMaxHeight,
    groupPadding = style.groupPadding,
    headingStyle = style.headingStyle,
    headingColor = style.headingColor,
    headingHorizontalPadding = style.headingHorizontalPadding,
    headingVerticalPadding = style.headingVerticalPadding,
    emptyStyle = style.emptyStyle,
    emptyColor = style.headingColor,
    emptyPadding = style.emptyPadding,
    separatorColor = style.separatorColor,
    separatorThickness = style.separatorThickness,
)
