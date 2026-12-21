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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle

/**
 * The look and the texts of a [CodeEditor].
 *
 * @property block the look of the code block around the editor: its frame, the language, the line numbers, the code and
 * the button that copies it.
 * @property cursorColor the color of the cursor.
 * @property selectionColors the colors of selected text.
 * @property indent what Tab inserts at the start of a line, such as four spaces.
 * @property minHeight the least height of the code.
 * @property maxHeight the greatest height of the code, beyond which it scrolls.
 * @since 1.0.0
 */
@Immutable
public class CodeEditorStyle(
    public val block: CodeBlockStyle,
    public val cursorColor: Color,
    public val selectionColors: TextSelectionColors,
    public val indent: String,
    public val minHeight: Dp,
    public val maxHeight: Dp,
) {
    /**
     * Returns a copy of this [CodeEditorStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        block: CodeBlockStyle = this.block,
        cursorColor: Color = this.cursorColor,
        selectionColors: TextSelectionColors = this.selectionColors,
        indent: String = this.indent,
        minHeight: Dp = this.minHeight,
        maxHeight: Dp = this.maxHeight,
    ): CodeEditorStyle = CodeEditorStyle(
        block = block,
        cursorColor = cursorColor,
        selectionColors = selectionColors,
        indent = indent,
        minHeight = minHeight,
        maxHeight = maxHeight,
    )

    override fun equals(other: Any?): Boolean = other is CodeEditorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CodeEditorStyle(" +
        "block=$block, " +
        "cursorColor=$cursorColor, " +
        "selectionColors=$selectionColors, " +
        "indent=$indent, " +
        "minHeight=$minHeight, " +
        "maxHeight=$maxHeight)"

    private fun values(): List<Any?> = listOf(
        block,
        cursorColor,
        selectionColors,
        indent,
        minHeight,
        maxHeight,
    )
}
