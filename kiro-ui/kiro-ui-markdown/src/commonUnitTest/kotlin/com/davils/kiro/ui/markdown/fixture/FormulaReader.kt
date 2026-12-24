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

package com.davils.kiro.ui.markdown.fixture

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.SourceRange
import com.davils.kiro.ui.markdown.extension.BlockProgress
import com.davils.kiro.ui.markdown.extension.BlockReader

private val Endings: Map<String, BlockProgress> = mapOf("$$" to BlockProgress.End, "stop" to BlockProgress.Refuse)

internal class FormulaReader : BlockReader {
    override fun read(line: String): BlockProgress {
        check(line != "break") { "This reader breaks on purpose." }
        return Endings[line] ?: BlockProgress.Continue
    }

    override fun close(source: String, range: SourceRange): MarkdownBlock {
        check("bad" !in source) { "This formula breaks on purpose." }
        return Formula(source = source, range = range)
    }
}
