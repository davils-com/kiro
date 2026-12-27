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

import com.davils.kiro.ui.markdown.internal.NameMap
import com.davils.kiro.ui.markdown.parser.internal.inline.LinkScanner
import com.davils.kiro.ui.markdown.parser.internal.inline.LinkTarget

internal class Definitions(
    private val links: NameMap<LinkTarget> = NameMap(),
    private val footnotes: NameMap<Unit> = NameMap(),
) {
    val isEmpty: Boolean get() = links.isEmpty && footnotes.isEmpty

    fun link(label: String): LinkTarget? = links[label]

    fun hasFootnote(label: String): Boolean = label in footnotes

    fun addFootnote(label: String) {
        footnotes[label] = Unit
    }

    fun within(labels: List<String>): Definitions =
        Definitions(links = links.within(labels), footnotes = footnotes.within(labels))

    fun and(other: Definitions): Definitions =
        Definitions(links = links.and(other.links), footnotes = footnotes.and(other.footnotes))

    fun readFrom(text: String): Int {
        val scanner = LinkScanner(text)
        var position = 0
        while (text.getOrNull(position) == '[') {
            val definition = scanner.definitionAt(position) ?: return position
            val _ = links.add(name = definition.label, value = definition.target)
            position = definition.end
        }
        return position
    }

    override fun equals(other: Any?): Boolean =
        other is Definitions && links == other.links && footnotes == other.footnotes

    override fun hashCode(): Int = listOf(links, footnotes).hashCode()
}
