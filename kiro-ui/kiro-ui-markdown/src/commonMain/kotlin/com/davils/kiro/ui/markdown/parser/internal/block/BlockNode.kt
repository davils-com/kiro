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

internal sealed class BlockNode(val start: Int, val firstLine: Int) {
    val children: List<BlockNode>
        field = mutableListOf()

    var end: Int = start
        private set

    var lastLine: Int = firstLine
        private set

    open val isText: Boolean = false

    open val isOpaque: Boolean = false

    open val isBound: Boolean = false

    open fun holds(child: BlockNode): Boolean = false

    abstract fun continues(cursor: LineCursor): Continuation

    open fun add(line: String): Boolean = false

    open fun close(definitions: Definitions): Unit = Unit

    fun reach(line: SourceLine) {
        end = line.end
        lastLine = line.number
    }

    fun shrink(next: BlockNode) {
        end = maxOf(a = start, b = next.start - 1)
        lastLine = next.firstLine - 1
    }

    fun adopt(child: BlockNode) {
        children += child
    }

    fun abandonLast() {
        val _ = children.removeAt(children.lastIndex)
    }
}
