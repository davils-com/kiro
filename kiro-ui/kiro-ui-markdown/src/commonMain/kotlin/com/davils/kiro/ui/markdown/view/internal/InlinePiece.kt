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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.code.text.textPiecesOf
import com.davils.kiro.ui.components.primitive.linkedtext.TextLink

internal class InlinePiece(val text: AnnotatedString, val links: List<TextLink>)

internal fun inlinePiecesOf(writer: InlineWriter): List<InlinePiece> {
    val text = writer.build()
    val ranges = textPiecesOf(text = text, whole = writer.boxRanges)
    if (ranges.size == 1) return listOf(InlinePiece(text = text, links = writer.links))
    val links = linksIn(ranges = ranges, links = writer.links)
    return ranges.mapIndexed { index, range -> InlinePiece(text = text.subSequence(range), links = links[index]) }
}

private fun linksIn(ranges: List<TextRange>, links: List<TextLink>): List<List<TextLink>> {
    val found = List(ranges.size) { mutableListOf<TextLink>() }
    var first = 0
    links.forEach { link ->
        while (first < ranges.lastIndex && ranges[first].end <= link.start) first += 1
        var index = first
        while (index < ranges.size && ranges[index].start < link.end) {
            found[index] += link.within(ranges[index])
            index += 1
        }
    }
    return found
}

private fun TextLink.within(range: TextRange): TextLink = TextLink(
    start = maxOf(a = start, b = range.start) - range.start,
    end = minOf(a = end, b = range.end) - range.start,
    label = label,
    onClick = onClick,
)
