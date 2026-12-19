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

package com.davils.kiro.application.addon.shortcut.overview.internal

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.translation.core.format.Formats

internal class OverviewGroup(val title: String, val rows: List<OverviewRow>) {
    fun matching(query: String): OverviewGroup? {
        val found = rows.filter { row -> row.matches(query.trim()) }
        return OverviewGroup(title = title, rows = found).takeIf { found.isNotEmpty() }
    }

    override fun toString(): String = "OverviewGroup(rows=${rows.size})"
}

internal fun groupsOf(
    dispatcher: KeyDispatcher,
    level: ShortcutLevel,
    globalTitle: String,
    formats: Formats,
): List<OverviewGroup> {
    val levels = level.path.filter { found -> found.isHost || found.context != null }
    val groups = levels.distinctBy { found -> found.context }.map { found ->
        val actions = dispatcher.startableAt(found)
        val rows = actions.mapNotNull { action -> rowOf(dispatcher = dispatcher, action = action, formats = formats) }
        val title = found.context?.run { title.text(formats) }
        OverviewGroup(title = title ?: globalTitle, rows = rows)
    }
    return groups.filter { group -> group.rows.isNotEmpty() }
}

private fun rowOf(dispatcher: KeyDispatcher, action: ShortcutAction, formats: Formats): OverviewRow? {
    val keymap = dispatcher.keymap
    val keys = keymap.bindingsOf(action).map { binding -> shortcutText(binding, keymap.platform) }
    return OverviewRow(title = action.title.text(formats), keys = keys).takeIf { keys.isNotEmpty() }
}
