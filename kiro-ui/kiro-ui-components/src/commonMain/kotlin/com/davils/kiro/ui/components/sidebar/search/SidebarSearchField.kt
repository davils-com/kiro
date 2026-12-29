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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.inputgroup.InputGroupButtonSize
import com.davils.kiro.ui.components.inputgroup.InputGroupLayout
import com.davils.kiro.ui.components.sidebar.LocalIconCollapsed
import com.davils.kiro.ui.components.sidebar.LocalSidebar
import com.davils.kiro.ui.components.sidebar.SidebarMenuButton
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon

/**
 * The field of a search of a sidebar, for its header. What is typed is found by the [SidebarSearchHits] that share its
 * [state] and stand in the content of the sidebar while the query is not blank.
 *
 * The arrow keys down and up move the highlight through the hits, Enter takes the highlighted one and Escape empties
 * the field; the focus stays in the field all the time. While the sidebar is collapsed to its icons, a button with
 * the search icon stands in place of the field, opens the sidebar and brings the focus into the field.
 *
 * @param T the type of the values of the hits.
 * @param query the text of the field.
 * @param onQueryChange called with the new text when it is typed or emptied.
 * @param state joins the field with its hits.
 * @param modifier the modifier of the field.
 * @param options the texts and the limits of the search.
 * @param style the look of the search.
 * @since 1.0.0
 */
@Composable
public fun <T> SidebarSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    state: SidebarSearchState<T>,
    modifier: Modifier = Modifier,
    options: SidebarSearchOptions<T> = SidebarSearchOptions(),
    style: SidebarSearchStyle = sidebarSearchStyle(),
) {
    val sidebar = LocalSidebar.current.state
    val isCollapsed = LocalIconCollapsed.current
    val focus = remember { FocusRequester() }
    val placeholder = options.placeholder ?: ComponentTexts.combobox.search.text()
    LaunchedEffect(state, state.requests, isCollapsed) {
        if (state.isWanted) sidebar.show(isOpen = true)
        if (state.isWanted && !isCollapsed) {
            state.serve()
            focus.requestFocus()
        }
    }
    if (isCollapsed) {
        SidebarMenuButton(
            onClick = state::focus,
            modifier = modifier.semantics { contentDescription = placeholder },
            tooltip = placeholder,
        ) { Icon(icon = style.searchIcon, placement = IconPlacement.Inline) }
        return
    }
    InputGroupLayout(
        modifier = modifier.onPreviewKeyEvent { event ->
            handled(event = event, query = query, state = state) { onQueryChange("") }
        },
        enabled = true,
        isInvalid = false,
        style = style.field,
        focus = focus,
    ) {
        addon { Icon(icon = style.searchIcon, contentDescription = null) }
        input(value = query, onValueChange = onQueryChange, placeholder = placeholder)
        if (query.isNotEmpty()) {
            addon(align = InputGroupAlign.InlineEnd) {
                ClearButton(style) {
                    onQueryChange("")
                    focus.requestFocus()
                }
            }
        }
    }
}

@Composable
private fun ClearButton(style: SidebarSearchStyle, onClick: () -> Unit) {
    InputGroupButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = style.clearLabel },
        size = InputGroupButtonSize.IconXs,
        style = style.clearButton,
    ) { Icon(icon = style.clearIcon, placement = IconPlacement.Inline) }
}

private fun <T> handled(event: KeyEvent, query: String, state: SidebarSearchState<T>, onClear: () -> Unit): Boolean {
    if (event.type != KeyEventType.KeyDown || query.isEmpty()) return false
    val clear = {
        onClear()
        true
    }
    val actions = mapOf(
        Key.Escape to clear,
        Key.DirectionDown to { state.move(step = 1) },
        Key.DirectionUp to { state.move(step = -1) },
        Key.Enter to state::take,
        Key.NumPadEnter to state::take,
    )
    return actions[event.key]?.invoke() == true
}
