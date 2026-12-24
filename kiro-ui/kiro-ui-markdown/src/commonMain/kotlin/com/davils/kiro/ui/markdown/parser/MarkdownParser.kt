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

package com.davils.kiro.ui.markdown.parser

import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.extension.MarkdownExtension
import com.davils.kiro.ui.markdown.parser.internal.Reading
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.outcome.Outcome

/**
 * Reads Markdown into a [MarkdownDocument].
 *
 * Every text is Markdown, so nothing but its length can fail. The parser takes time in proportion to the text, also
 * when somebody wrote the text to slow it down, runs no HTML and loads nothing. It keeps no state and can be shared.
 *
 * @param extensions what the parser reads besides its dialect; the first one that knows a line or a character wins.
 * @property dialect the rules of the text.
 * @property hasFrontMatter whether lines between two `---` at the start of a text are its front matter instead of a
 *   part of the document.
 * @since 1.0.0
 */
public class MarkdownParser(
    extensions: List<MarkdownExtension> = emptyList(),
    public val dialect: MarkdownDialect = MarkdownDialect.GitHub,
    public val hasFrontMatter: Boolean = false,
) {
    /**
     * What the parser reads besides its dialect.
     *
     * @since 1.0.0
     */
    public val extensions: List<MarkdownExtension> = extensions.immutableList()

    /**
     * Reads a text.
     *
     * @param text the text, with any line breaks.
     * @return the document, or the reason why the text was not read.
     * @since 1.0.0
     */
    public fun parse(text: String): Outcome<MarkdownDocument, MarkdownFailure> = Reading(this).append(text)

    override fun equals(other: Any?): Boolean = other is MarkdownParser && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "MarkdownParser(extensions=$extensions, dialect=$dialect, hasFrontMatter=$hasFrontMatter)"

    private fun values(): List<Any?> = listOf(extensions, dialect, hasFrontMatter)
}
