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

package com.davils.kiro.ui.markdown.document

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.markdown.document.internal.outlineOf
import com.davils.kore.core.collection.immutableList

/**
 * What a Markdown text says, as an immutable tree.
 *
 * @param blocks the blocks, from the top to the bottom.
 * @param footnotes the footnotes the blocks refer to, in the order of their first reference.
 * @property frontMatter the lines between the marks at the start of the text, such as a YAML header, or `null`.
 * @since 1.0.0
 */
@Immutable
public class MarkdownDocument(
    blocks: List<MarkdownBlock>,
    footnotes: List<Footnote> = emptyList(),
    public val frontMatter: String? = null,
) {
    /**
     * The blocks, from the top to the bottom.
     *
     * @since 1.0.0
     */
    public val blocks: List<MarkdownBlock> = blocks.immutableList()

    /**
     * The footnotes the blocks refer to, in the order of their first reference.
     *
     * @since 1.0.0
     */
    public val footnotes: List<Footnote> = footnotes.immutableList()

    /**
     * The headings that stand on their own, in their order. A heading inside a quote or a list is not part of it.
     *
     * @since 1.0.0
     */
    public val outline: List<OutlineEntry> by lazy(LazyThreadSafetyMode.PUBLICATION) { outlineOf(blocks) }

    /**
     * Returns a copy of this document with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        blocks: List<MarkdownBlock> = this.blocks,
        footnotes: List<Footnote> = this.footnotes,
        frontMatter: String? = this.frontMatter,
    ): MarkdownDocument = MarkdownDocument(blocks = blocks, footnotes = footnotes, frontMatter = frontMatter)

    override fun equals(other: Any?): Boolean =
        other is MarkdownDocument && (this === other || values() == other.values())

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "MarkdownDocument(blocks=$blocks, footnotes=$footnotes, frontMatter=${frontMatter ?: "null"})"

    private fun values(): List<Any?> = listOf(blocks, footnotes, frontMatter)

    /**
     * Holds the empty document.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A document that says nothing.
         *
         * @since 1.0.0
         */
        public val Empty: MarkdownDocument = MarkdownDocument(emptyList())
    }
}
