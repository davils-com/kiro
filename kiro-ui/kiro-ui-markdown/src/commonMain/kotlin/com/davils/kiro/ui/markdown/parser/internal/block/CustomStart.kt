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

import com.davils.kiro.ui.markdown.extension.BlockSyntax
import com.davils.kore.core.failure.isolated

internal class CustomStart(private val syntax: BlockSyntax) : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val line = cursor.text.substring(cursor.next).takeUnless { cursor.isIndented }
        val reader = line?.let { text -> isolated { syntax.open(text) }.getOrNull() } ?: return false
        cursor.skipIndent()
        blocks.open(CustomNode(line = blocks.line, reader = reader))
        return true
    }
}
