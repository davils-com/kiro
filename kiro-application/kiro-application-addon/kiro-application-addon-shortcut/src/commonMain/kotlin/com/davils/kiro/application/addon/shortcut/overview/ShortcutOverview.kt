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

package com.davils.kiro.application.addon.shortcut.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel
import com.davils.kiro.application.addon.shortcut.overview.internal.OverviewGroup
import com.davils.kiro.application.addon.shortcut.overview.internal.OverviewRow
import com.davils.kiro.application.addon.shortcut.overview.internal.groupsOf
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.initialFocus
import com.davils.kiro.ui.core.translation.LocalFormats

/**
 * A dialog with the shortcuts that work right now: those of the contexts around the element that had the focus when it
 * opened, the innermost first, and those of the whole application. An action that nothing handles at the moment, or
 * that no key starts, is left out. Place it inside a `ShortcutHost`, such as in the shell of the navigation.
 *
 * @param open whether the overview is open.
 * @param onOpenChange called with `false` when it asks to be closed.
 * @param modifier the modifier of the panel.
 * @param style the look and the texts.
 * @since 1.0.0
 */
@Composable
public fun ShortcutOverview(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: ShortcutOverviewStyle = shortcutOverviewStyle(),
) {
    val dispatcher = LocalKeyDispatcher.current ?: return
    val host = LocalShortcutLevel.current?.host ?: return
    val formats = LocalFormats.current
    val level = remember(dispatcher, host, open) { host.focused() }
    val groups = remember(dispatcher, level, open, formats) {
        groupsOf(dispatcher = dispatcher, level = level, globalTitle = style.globalTitle, formats = formats)
    }
    Dialog(open = open, onOpenChange = onOpenChange, modifier = modifier, style = style.dialog) {
        Column(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            DialogTitle(text = style.title, style = style.dialog)
            Searched(groups = groups, style = style)
        }
    }
}

/**
 * The overview together with the action that opens it: while this call is in the composition, [action] shows it.
 *
 * @param action the action of the application, such as one described with `Primary+Slash`.
 * @param modifier the modifier of the panel.
 * @param style the look and the texts.
 * @since 1.0.0
 */
@Composable
public fun ShortcutOverview(
    action: ShortcutAction,
    modifier: Modifier = Modifier,
    style: ShortcutOverviewStyle = shortcutOverviewStyle(),
) {
    var isOpen by remember { mutableStateOf(false) }
    ShortcutHandler(action) { isOpen = true }
    ShortcutOverview(open = isOpen, onOpenChange = { shown -> isOpen = shown }, modifier = modifier, style = style)
}

@Composable
private fun Searched(groups: List<OverviewGroup>, style: ShortcutOverviewStyle) {
    var query by remember { mutableStateOf("") }
    val found = remember(groups, query) { groups.mapNotNull { group -> group.matching(query) } }
    Input(
        value = query,
        onValueChange = { text -> query = text },
        modifier = Modifier.fillMaxWidth().initialFocus(),
        placeholder = style.placeholder,
        style = style.search,
    )
    Column(
        modifier = Modifier.heightIn(max = style.maxHeight).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        if (found.isEmpty()) Text(text = style.emptyText, style = style.rowStyle, color = style.emptyColor)
        found.forEach { group -> Group(group = group, style = style) }
    }
}

@Composable
private fun Group(group: OverviewGroup, style: ShortcutOverviewStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(style.rowGap)) {
        Text(
            text = group.title,
            modifier = Modifier.semantics { heading() },
            style = style.groupStyle,
            color = style.groupColor,
        )
        group.rows.forEach { row -> Row(row = row, style = style) }
    }
}

@Composable
private fun Row(row: OverviewRow, style: ShortcutOverviewStyle) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = row.title, modifier = Modifier.weight(1f), style = style.rowStyle)
        Row(horizontalArrangement = Arrangement.spacedBy(style.keyGap)) {
            row.keys.forEach { text -> Kbd(style = style.key) { Text(text) } }
        }
    }
}
