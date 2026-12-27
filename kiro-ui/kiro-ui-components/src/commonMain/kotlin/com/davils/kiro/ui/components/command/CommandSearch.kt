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

import com.davils.kiro.ui.components.command.search.ranked
import com.davils.kiro.ui.components.menu.MenuIdentity
import com.davils.kiro.ui.components.primitive.item.itemKeysOf

internal fun pageOf(sections: List<CommandSection>, pages: List<CommandPage>): List<CommandSection> =
    pages.fold(sections) { current, page -> childOf(sections = current, page = page) ?: current }

internal fun identityOf(item: CommandItem, heading: String?): MenuIdentity =
    MenuIdentity(group = heading, value = item.key)

internal fun visibleSections(sections: List<CommandSection>, query: String): List<CommandSection> {
    if (query.isBlank()) return sections
    return sections.mapNotNull { section -> filteredGroup(section = section, query = query) }
}

private fun childOf(sections: List<CommandSection>, page: CommandPage): List<CommandSection>? {
    val groups = sections.filterIsInstance<CommandSection.Group>()
    val items = groups.flatMap { group -> group.items.map { item -> group.heading to item } }
    val keys = itemKeysOf(items.map { (heading, item) -> identityOf(item = item, heading = heading) })
    val held = items.getOrNull(keys.indexOf(page.identity))?.second
    val named = items.map { (_, item) -> item }.firstOrNull { item -> item.page != null && item.label == page.label }
    return (held ?: named.takeIf { page.identity == null })?.page
}

private fun filteredGroup(section: CommandSection, query: String): CommandSection? {
    val group = section as? CommandSection.Group ?: return null
    val items = ranked(items = group.items, query = query) { item -> item.keywords + item.label }
    return group.copy(items = items).takeIf { items.isNotEmpty() }
}
