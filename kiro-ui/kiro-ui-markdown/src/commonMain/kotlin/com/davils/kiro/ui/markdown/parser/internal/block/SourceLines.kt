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

private const val UNKNOWN: Char = '\uFFFD'
private const val NOTHING: Char = '\u0000'

internal fun linesOf(source: CharSequence, range: IntRange): Sequence<SourceLine> = sequence {
    var start = range.first
    val limit = range.last + 1
    var number = 0
    while (start < limit) {
        var end = start
        while (end < limit && source[end] != '\n' && source[end] != '\r') end += 1
        val text = source.substring(startIndex = start, endIndex = end)
        val known = text.replace(oldChar = NOTHING, newChar = UNKNOWN)
        yield(SourceLine(text = known, start = start, end = end, number = number))
        val isPair = source.startsWith(prefix = "\r\n", startIndex = end)
        start = end + (2.takeIf { isPair } ?: 1)
        number += 1
    }
}
