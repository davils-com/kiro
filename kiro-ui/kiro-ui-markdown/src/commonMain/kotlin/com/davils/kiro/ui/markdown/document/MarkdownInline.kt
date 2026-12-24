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
 * A part of the text of a [MarkdownBlock].
 *
 * @since 1.0.0
 */
@Immutable
public sealed class MarkdownInline {
    internal abstract fun values(): List<Any?>

    override fun equals(other: Any?): Boolean = other is MarkdownInline && (this === other || all() == other.all())

    override fun hashCode(): Int = all().hashCode()

    override fun toString(): String = "${this::class.simpleName.orEmpty()}${values()}"

    private fun all(): List<Any?> = listOf(this::class, values())

    /**
     * Running text.
     *
     * @property text the text, without escapes.
     * @since 1.0.0
     */
    public class Text(public val text: String) : MarkdownInline() {
        override fun values(): List<Any?> = listOf(text)
    }

    /**
     * Text that stands out.
     *
     * @param content the parts of the text.
     * @since 1.0.0
     */
    public class Strong(content: List<MarkdownInline>) : MarkdownInline() {
        /**
         * The parts of the text.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = content
    }

    /**
     * Text that is stressed.
     *
     * @param content the parts of the text.
     * @since 1.0.0
     */
    public class Emphasis(content: List<MarkdownInline>) : MarkdownInline() {
        /**
         * The parts of the text.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = content
    }

    /**
     * Text that no longer holds.
     *
     * @param content the parts of the text.
     * @since 1.0.0
     */
    public class Strikethrough(content: List<MarkdownInline>) : MarkdownInline() {
        /**
         * The parts of the text.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = content
    }

    /**
     * Code in a line.
     *
     * @property text the code.
     * @since 1.0.0
     */
    public class Code(public val text: String) : MarkdownInline() {
        override fun values(): List<Any?> = listOf(text)
    }

    /**
     * A link.
     *
     * @property destination where the link leads, as the document wrote it. It comes from the document and can be any
     *   text, so check it before you follow it.
     * @property title what the link says about its destination, or `null`.
     * @param content the parts of the text of the link.
     * @since 1.0.0
     */
    public class Link(
        public val destination: String,
        public val title: String?,
        content: List<MarkdownInline>,
    ) : MarkdownInline() {
        /**
         * The parts of the text of the link.
         *
         * @since 1.0.0
         */
        public val content: List<MarkdownInline> = content.immutableList()

        override fun values(): List<Any?> = listOf(destination, title, content)
    }

    /**
     * An image.
     *
     * @property destination where the image is found, as the document wrote it.
     * @property title what the image says about itself, or `null`.
     * @property description what the image shows, for a reader who does not see it.
     * @since 1.0.0
     */
    public class Image(
        public val destination: String,
        public val title: String?,
        public val description: String,
    ) : MarkdownInline() {
        override fun values(): List<Any?> = listOf(destination, title, description)
    }

    /**
     * HTML in a line, which Kiro shows as text and never runs.
     *
     * @property text the HTML.
     * @since 1.0.0
     */
    public class Html(public val text: String) : MarkdownInline() {
        override fun values(): List<Any?> = listOf(text)
    }

    /**
     * The mark of a footnote.
     *
     * @property label the label of the footnote, under which [MarkdownDocument.footnotes] hold it.
     * @since 1.0.0
     */
    public class FootnoteReference(public val label: String) : MarkdownInline() {
        override fun values(): List<Any?> = listOf(label)
    }

    /**
     * The end of a line that the text asked for.
     *
     * @since 1.0.0
     */
    public class LineBreak : MarkdownInline() {
        override fun values(): List<Any?> = emptyList()
    }

    /**
     * The end of a line in the source, which reads like a space.
     *
     * @since 1.0.0
     */
    public class SoftBreak : MarkdownInline() {
        override fun values(): List<Any?> = emptyList()
    }

    /**
     * A part of a text that an extension reads. Two of the same class are equal when their sources are.
     *
     * @property source the text the part was read from, which is shown when nothing draws the part.
     * @since 1.0.0
     */
    public open class Custom(public val source: String) : MarkdownInline() {
        final override fun values(): List<Any?> = listOf(source)
    }
}
