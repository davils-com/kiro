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

package com.davils.kiro.application.addon.navigation.menu.internal

internal fun entriesIn(entry: MenuEntry): List<MenuEntry> = when (entry) {
    is MenuEntry.Group -> entry.entries
    is MenuEntry.Section -> entry.entries
    is MenuEntry.Item, is MenuEntry.Action, is MenuEntry.Command -> emptyList()
    is MenuEntry.Live<*>, is MenuEntry.Separator -> emptyList()
}

internal fun withoutSections(entries: List<MenuEntry>): List<MenuEntry> = entries.flatMap { entry ->
    (entry as? MenuEntry.Section)?.let { section -> withoutSections(section.entries) } ?: listOf(entry)
}
