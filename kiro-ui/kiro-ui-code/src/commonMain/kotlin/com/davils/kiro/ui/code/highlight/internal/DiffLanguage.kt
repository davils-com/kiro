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

package com.davils.kiro.ui.code.highlight.internal

import com.davils.kiro.ui.code.highlight.CodeLanguage
import com.davils.kiro.ui.code.highlight.CodeToken
import com.davils.kiro.ui.code.highlight.LineState
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.TokenizedLine

private val marks: List<Pair<String, TokenKind>> = listOf(
    "+++" to TokenKind.Heading,
    "---" to TokenKind.Heading,
    "diff " to TokenKind.Heading,
    "index " to TokenKind.Comment,
    "@@" to TokenKind.Annotation,
    "+" to TokenKind.Added,
    "-" to TokenKind.Removed,
)

internal object DiffLanguage : CodeLanguage {
    override val name: String = "diff"

    override val aliases: Set<String> = setOf("patch")

    override fun tokenize(line: String, state: LineState): TokenizedLine {
        val kind = marks.firstOrNull { [mark, _] -> line.startsWith(mark) }?.second
        val token = kind?.let { found -> CodeToken(kind = found, start = 0, end = line.length) }
        return TokenizedLine(listOfNotNull(token))
    }
}
