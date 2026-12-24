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

package com.davils.kiro.ui.diagram.markdown

import com.davils.kiro.ui.diagram.view.DiagramParser
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.extension.MarkdownExtension
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kore.core.outcome.getOrNull

private const val LANGUAGE: String = "mermaid"

/**
 * Returns the extension that shows blocks of code in the language `mermaid` as diagrams.
 *
 * A diagram that cannot be read stays a block of code. One that is wider than the text scrolls.
 *
 * @return the extension for a `MarkdownParser`.
 * @since 1.0.0
 */
public fun markdownDiagrams(): MarkdownExtension = markdownExtension("diagrams") {
    showBlock { block ->
        val code = (block as? MarkdownBlock.Code)?.takeIf { found -> found.language == LANGUAGE }
        val diagram = code?.let { found -> DiagramParser.parse(found.code).getOrNull() }
        diagram?.let { found -> { DiagramBlock(found) } }
    }
}
