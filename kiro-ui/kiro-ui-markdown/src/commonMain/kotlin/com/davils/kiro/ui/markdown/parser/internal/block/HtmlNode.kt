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

internal class HtmlNode(line: SourceLine, private val kind: HtmlBlockKind) : BlockNode(line.start, line.number) {
    private val lines = mutableListOf<String>()

    val html: String get() = lines.joinToString(separator = "\n").trimEnd('\n')

    override val isText: Boolean = true

    override val isOpaque: Boolean = true

    override fun continues(cursor: LineCursor): Continuation =
        Continuation.Unmatched.takeIf { kind.ends.isEmpty() && cursor.isBlank } ?: Continuation.Matched

    override fun add(line: String): Boolean {
        lines += line
        return kind.ends.any { end -> line.contains(other = end, ignoreCase = true) }
    }
}
