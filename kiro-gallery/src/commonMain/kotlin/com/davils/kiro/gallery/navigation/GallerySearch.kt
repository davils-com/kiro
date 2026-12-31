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

package com.davils.kiro.gallery.navigation

import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.translation.core.format.Formats

private const val SEPARATOR: String = "\n"

internal fun searchOf(query: String, formats: Formats): ((MenuNode) -> Boolean)? {
    val needle = query.trim()
    if (needle.isEmpty()) return null
    return { node -> labelOf(node = node, formats = formats).contains(needle, ignoreCase = true) }
}

private fun labelOf(node: MenuNode, formats: Formats): String = when (node) {
    is MenuNode.Item -> keywordsOf(node.label.text(formats))
    is MenuNode.Action -> node.label.text(formats)
    is MenuNode.Command -> node.label.text(formats)
    is MenuNode.Group -> node.label.text(formats)
    is MenuNode.Separator -> ""
}

private fun keywordsOf(label: String): String {
    val demo = demos.firstOrNull { candidate -> candidate.name == label }
    val titles = demo?.sections.orEmpty().flatMap { section -> listOf(section.name, section.title) }
    return titles.joinToString(separator = SEPARATOR, prefix = label + SEPARATOR)
}
