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

package com.davils.kiro.ui.math.markdown

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.SourceRange
import com.davils.kiro.ui.markdown.extension.BlockProgress
import com.davils.kiro.ui.markdown.extension.BlockReader

internal class FormulaBlockReader(private val marks: FormulaMarks) : BlockReader {
    override fun read(line: String): BlockProgress =
        BlockProgress.End.takeIf { line.trimEnd().endsWith(marks.close) } ?: BlockProgress.Continue

    override fun close(source: String, range: SourceRange): MarkdownBlock {
        val body = source.trim().removePrefix(marks.open)
        val formula = body.removeSuffix(marks.close)
        if (formula != body) return FormulaBlock(source = source, range = range, formula = formula.trim())
        return MarkdownBlock.Paragraph(content = listOf(MarkdownInline.Text(source)), range = range)
    }
}
