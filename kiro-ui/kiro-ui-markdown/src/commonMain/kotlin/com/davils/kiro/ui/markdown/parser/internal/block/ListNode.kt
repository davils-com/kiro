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

internal class ListNode(line: SourceLine, val marker: ListMarker) : BlockNode(line.start, line.number) {
    var isTight: Boolean = true
        private set

    override fun holds(child: BlockNode): Boolean = child is ItemNode

    override fun continues(cursor: LineCursor): Continuation = Continuation.Matched

    override fun close(definitions: Definitions) {
        isTight = !hasGap(children) && children.none { item -> hasGap(item.children) }
    }

    private fun hasGap(nodes: List<BlockNode>): Boolean =
        nodes.zipWithNext().any { [node, next] -> node.lastLine < next.firstLine - 1 }
}
