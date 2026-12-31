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

internal fun joinedOf(entries: List<MenuEntry>): List<MenuEntry> {
    val named = entries.filter { entry -> keyOf(entry) != null }.groupBy(::keyOf)
    return entries.mapNotNull { entry -> joinedOf(entry = entry, same = named[keyOf(entry)].orEmpty()) }
}

private fun joinedOf(entry: MenuEntry, same: List<MenuEntry>): MenuEntry? {
    if (same.isNotEmpty() && same.first() !== entry) return null
    val others = same.drop(1).flatMap(::entriesIn)
    return when (entry) {
        is MenuEntry.Group -> entry.withEntries(joinedOf(entry.entries + others))
        is MenuEntry.Section -> entry.withEntries(joinedOf(entry.entries + others))
        is MenuEntry.Item, is MenuEntry.Action, is MenuEntry.Command -> entry
        is MenuEntry.Live<*>, is MenuEntry.Separator -> entry
    }
}

private fun keyOf(entry: MenuEntry): Pair<Boolean, String>? {
    val section = (entry as? MenuEntry.Section)?.id
    val group = (entry as? MenuEntry.Group)?.id
    return (section ?: group)?.let { id -> (section != null) to id }
}
