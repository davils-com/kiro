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

package com.davils.kiro.ui.markdown.document.internal

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.OutlineEntry
import com.davils.kiro.ui.markdown.document.plainText
import com.davils.kiro.ui.markdown.internal.NameMap

private const val SECTION: String = "section"

internal fun outlineOf(blocks: List<MarkdownBlock>): List<OutlineEntry> {
    val taken = NameMap<Int>()
    return blocks.filterIsInstance<MarkdownBlock.Heading>().map { heading ->
        val text = heading.content.plainText().trim()
        OutlineEntry(id = idOf(text = text, taken = taken), text = text, heading = heading)
    }
}

private fun idOf(text: String, taken: NameMap<Int>): String {
    val slug = slugOf(text)
    var count = taken[slug] ?: 0
    var id = "$slug-$count".takeIf { count > 0 } ?: slug
    while (count > 0 && id in taken) {
        count += 1
        id = "$slug-$count"
    }
    taken[slug] = count + 1
    if (id !in taken) taken[id] = 1
    return id
}

private fun slugOf(text: String): String {
    val kept = text.lowercase().filter { character -> character.isLetterOrDigit() || character in " -_" }
    return kept.replace(oldChar = ' ', newChar = '-').ifEmpty { SECTION }
}
