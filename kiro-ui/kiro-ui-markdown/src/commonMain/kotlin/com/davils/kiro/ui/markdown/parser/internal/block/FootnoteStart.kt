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

import com.davils.kiro.ui.markdown.parser.internal.inline.normalized

private const val OPEN: String = "[^"
private const val CLOSE: String = "]:"

internal object FootnoteStart : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val line = cursor.text.substring(cursor.next)
        val end = line.indexOf(CLOSE)
        val isPossible = line.startsWith(OPEN) && end > OPEN.length && !cursor.isIndented && !blocks.isDeep
        val label = line.takeIf { isPossible }?.substring(startIndex = 1, endIndex = end)
        val hasBreak = label?.any { character -> character.isWhitespace() || character in "[]" }
        if (label == null || hasBreak == true) return false
        cursor.skipIndent()
        cursor.skip(end + CLOSE.length)
        cursor.skipIndent()
        blocks.openFootnote(normalized(label))
        return true
    }
}
