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

package com.davils.kiro.ui.markdown.parser.internal.block

import com.davils.kiro.ui.markdown.parser.internal.inline.LinkScanner
import com.davils.kiro.ui.markdown.parser.internal.inline.LinkTarget

internal class Definitions(
    private val links: MutableMap<String, LinkTarget> = mutableMapOf(),
    private val footnotes: MutableSet<String> = mutableSetOf(),
) {
    val isEmpty: Boolean get() = links.isEmpty() && footnotes.isEmpty()

    fun link(label: String): LinkTarget? = links[label]

    fun hasFootnote(label: String): Boolean = label in footnotes

    fun addFootnote(label: String) {
        footnotes += label
    }

    fun within(labels: Set<String>): Definitions {
        val linked = labels.filter { label -> label in links }
        return Definitions(
            links = linked.associateWithTo(mutableMapOf()) { label -> links.getValue(label) },
            footnotes = labels.filterTo(mutableSetOf()) { label -> label in footnotes },
        )
    }

    fun and(other: Definitions): Definitions {
        val merged = other.links.toMutableMap()
        merged.putAll(links)
        return Definitions(links = merged, footnotes = (footnotes + other.footnotes).toMutableSet())
    }

    fun readFrom(text: String): Int {
        val scanner = LinkScanner(text)
        var position = 0
        while (text.getOrNull(position) == '[') {
            val definition = scanner.definitionAt(position) ?: return position
            if (definition.label !in links) links[definition.label] = definition.target
            position = definition.end
        }
        return position
    }

    override fun equals(other: Any?): Boolean =
        other is Definitions && links == other.links && footnotes == other.footnotes

    override fun hashCode(): Int = listOf(links, footnotes).hashCode()
}
