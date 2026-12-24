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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.codeeditor.CodeEditorStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.markdown.view.MarkdownStyle

/**
 * The look of a [MarkdownEditor].
 *
 * @property editor the look of the text field: its frame, its marks, the cursor and what Tab inserts.
 * @property preview the look of the document.
 * @property previewShape the shape around the document.
 * @property previewBackground the color behind the document.
 * @property previewBorder the line around the document.
 * @property previewPadding the space between the frame and the document.
 * @property emptyStyle the type of the hint in place of an empty document.
 * @property emptyColor the color of that hint.
 * @property height the height of the text and the document, at most what the place of the editor leaves.
 * @property splitWidth the least width at which the text and the document stand side by side.
 * @property gap the space between the buttons, the choice of the view and the text.
 * @property toolbarGap the space between two buttons.
 * @since 1.0.0
 */
@Immutable
public class MarkdownEditorStyle(
    public val editor: CodeEditorStyle,
    public val preview: MarkdownStyle,
    public val previewShape: Shape,
    public val previewBackground: Color,
    public val previewBorder: Border,
    public val previewPadding: PaddingValues,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
    public val height: Dp,
    public val splitWidth: Dp,
    public val gap: Dp,
    public val toolbarGap: Dp,
) {
    /**
     * Returns a copy of this [MarkdownEditorStyle] with the given values replaced and every other value kept.
     *
     * @param editor the new value of [editor].
     * @param preview the new value of [preview].
     * @param previewShape the new value of [previewShape].
     * @param previewBackground the new value of [previewBackground].
     * @param previewBorder the new value of [previewBorder].
     * @param previewPadding the new value of [previewPadding].
     * @param emptyStyle the new value of [emptyStyle].
     * @param emptyColor the new value of [emptyColor].
     * @param height the new value of [height].
     * @param splitWidth the new value of [splitWidth].
     * @param gap the new value of [gap].
     * @param toolbarGap the new value of [toolbarGap].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        editor: CodeEditorStyle = this.editor,
        preview: MarkdownStyle = this.preview,
        previewShape: Shape = this.previewShape,
        previewBackground: Color = this.previewBackground,
        previewBorder: Border = this.previewBorder,
        previewPadding: PaddingValues = this.previewPadding,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
        height: Dp = this.height,
        splitWidth: Dp = this.splitWidth,
        gap: Dp = this.gap,
        toolbarGap: Dp = this.toolbarGap,
    ): MarkdownEditorStyle = MarkdownEditorStyle(
        editor = editor,
        preview = preview,
        previewShape = previewShape,
        previewBackground = previewBackground,
        previewBorder = previewBorder,
        previewPadding = previewPadding,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
        height = height,
        splitWidth = splitWidth,
        gap = gap,
        toolbarGap = toolbarGap,
    )

    override fun equals(other: Any?): Boolean = other is MarkdownEditorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MarkdownEditorStyle(" +
        "editor=$editor, " +
        "preview=$preview, " +
        "previewShape=$previewShape, " +
        "previewBackground=$previewBackground, " +
        "previewBorder=$previewBorder, " +
        "previewPadding=$previewPadding, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor, " +
        "height=$height, " +
        "splitWidth=$splitWidth, " +
        "gap=$gap, " +
        "toolbarGap=$toolbarGap)"

    private fun values(): List<Any?> = listOf(
        editor,
        preview,
        previewShape,
        previewBackground,
        previewBorder,
        previewPadding,
        emptyStyle,
        emptyColor,
        height,
        splitWidth,
        gap,
        toolbarGap,
    )
}
