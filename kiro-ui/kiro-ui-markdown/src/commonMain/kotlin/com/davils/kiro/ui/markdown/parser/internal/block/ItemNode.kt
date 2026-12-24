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

internal class ItemNode(line: SourceLine, private val marker: ListMarker) : BlockNode(line.start, line.number) {
    override fun holds(child: BlockNode): Boolean = child !is ItemNode

    override fun continues(cursor: LineCursor): Continuation {
        val width = marker.offset + marker.padding
        val isBlank = cursor.isBlank
        val isInside = cursor.indent >= width && !isBlank
        val isGap = isBlank && children.isNotEmpty()
        if (isInside) cursor.skipColumns(width)
        if (isGap) cursor.skipIndent()
        return Continuation.Matched.takeIf { isInside || isGap } ?: Continuation.Unmatched
    }
}
