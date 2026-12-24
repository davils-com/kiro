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
import com.davils.kore.core.collection.immutableList

/**
 * A block of a [MarkdownDocument], such as a paragraph or a list.
 *
 * @since 1.0.0
 */
@Immutable
public sealed class MarkdownBlock {
    /**
     * Where the block stands in the source.
     *
     * @since 1.0.0
     */
    public abstract val range: SourceRange

    internal abstract fun values(): List<Any?>

    override fun equals(other: Any?): Boolean = other is MarkdownBlock && (this === other || all() == other.all())

    override fun hashCode(): Int = all().hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}${values()}"

    private fun all(): List<Any?> = listOf(this::class, range, values())

    /**
     * A heading.
     *
     * @property level the level, from `1` for the title to `6`.
     * @param content the parts of its text.
     * @property range where the heading stands in the source.
     * @throws IllegalArgumentException if [level] is not between `1` and `6`.
     * @since 1.0.0
     */
    public class Heading(
        public val level: Int,
        content: List<MarkdownInline>,
        override val range: SourceRange,
    ) : MarkdownBlock() {
        init {
            require(level in 1..LEVELS) { "A heading has a level between 1 and $LEVELS, not $level." }
        }

        /**
         * The parts of its text.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = listOf(level, content)
    }

    /**
     * A paragraph.
     *
     * @param content the parts of its text.
     * @property range where the paragraph stands in the source.
     * @since 1.0.0
     */
    public class Paragraph(content: List<MarkdownInline>, override val range: SourceRange) : MarkdownBlock() {
        /**
         * The parts of its text.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = content
    }

    /**
     * A block of code.
     *
     * @property code the code, with lines separated by `\n`.
     * @property info what the document wrote behind the fence, or an empty text.
     * @property range where the block stands in the source.
     * @since 1.0.0
     */
    public class Code(
        public val code: String,
        public val info: String,
        override val range: SourceRange,
    ) : MarkdownBlock() {
        /**
         * The name of the language, which is the first word of [info], or `null` if the document names none.
         *
         * @since 1.0.0
         */
        public val language: String? = info.substringBefore(' ').takeIf { name -> name.isNotEmpty() }

        override fun values(): List<Any?> = listOf(code, info)
    }

    /**
     * A block that is quoted.
     *
     * @param blocks the quoted blocks.
     * @property range where the quote stands in the source.
     * @since 1.0.0
     */
    public class Quote(blocks: List<MarkdownBlock>, override val range: SourceRange) : MarkdownBlock() {
        /**
         * The quoted blocks.
         *
         * @since 1.0.0
         */
        public val blocks: List<MarkdownBlock> = blocks.immutableList()

        override fun values(): List<Any?> = blocks
    }

    /**
     * A quote that tells its reader something, such as a warning.
     *
     * @property kind what the callout is.
     * @param blocks the blocks of the callout.
     * @property range where the callout stands in the source.
     * @since 1.0.0
     */
    public class Callout(
        public val kind: CalloutKind,
        blocks: List<MarkdownBlock>,
        override val range: SourceRange,
    ) : MarkdownBlock() {
        /**
         * The blocks of the callout.
         *
         * @since 1.0.0
         */
        public val blocks: List<MarkdownBlock> = blocks.immutableList()

        override fun values(): List<Any?> = listOf(kind, blocks)
    }

    /**
     * A list.
     *
     * @param items the items, from the first to the last.
     * @property start the number of the first item, or `null` for a list with bullets.
     * @property isTight whether the items stand close together, because no blank line separates them.
     * @property range where the list stands in the source.
     * @since 1.0.0
     */
    public class Listing(
        items: List<ListItem>,
        public val start: Int?,
        public val isTight: Boolean,
        override val range: SourceRange,
    ) : MarkdownBlock() {
        /**
         * The items, from the first to the last.
         *
         * @since 1.0.0
         */
        public val items: List<ListItem> = items.immutableList()

        override fun values(): List<Any?> = listOf(items, start, isTight)
    }

    /**
     * A table.
     *
     * @param columns how each column is aligned.
     * @param header the cells of the first row, one for each column.
     * @param rows the other rows. A row can have fewer cells than there are columns.
     * @property range where the table stands in the source.
     * @since 1.0.0
     */
    public class Table(
        columns: List<ColumnAlignment>,
        header: List<TableCell>,
        rows: List<List<TableCell>>,
        override val range: SourceRange,
    ) : MarkdownBlock() {
        /**
         * How each column is aligned.
         *
         * @since 1.0.0
         */
        public val columns: List<ColumnAlignment> = columns.immutableList()

        /**
         * The cells of the first row, one for each column.
         *
         * @since 1.0.0
         */
        public val header: List<TableCell> = header.immutableList()

        /**
         * The other rows.
         *
         * @since 1.0.0
         */
        public val rows: List<List<TableCell>> = rows.immutableList()

        override fun values(): List<Any?> = listOf(columns, header, rows)
    }

    /**
     * A line that separates two parts of a document.
     *
     * @property range where the line stands in the source.
     * @since 1.0.0
     */
    public class Rule(override val range: SourceRange) : MarkdownBlock() {
        override fun values(): List<Any?> = emptyList()
    }

    /**
     * A block of HTML, which Kiro shows as text and never runs.
     *
     * @property text the HTML.
     * @property range where the block stands in the source.
     * @since 1.0.0
     */
    public class Html(public val text: String, override val range: SourceRange) : MarkdownBlock() {
        override fun values(): List<Any?> = listOf(text)
    }

    /**
     * A block that an extension reads. Two of the same class are equal when their sources and their ranges are.
     *
     * @property source the text the block was read from, which is shown when nothing draws the block.
     * @property range where the block stands in the source.
     * @since 1.0.0
     */
    public open class Custom(
        public val source: String,
        final override val range: SourceRange,
    ) : MarkdownBlock() {
        final override fun values(): List<Any?> = listOf(source)
    }

    private companion object {
        private const val LEVELS: Int = 6
    }
}
