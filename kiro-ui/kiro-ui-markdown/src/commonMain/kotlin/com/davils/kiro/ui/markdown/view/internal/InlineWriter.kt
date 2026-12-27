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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.davils.kiro.ui.components.primitive.linkedtext.TextLink
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.childrenOf
import com.davils.kiro.ui.markdown.document.flat
import com.davils.kiro.ui.markdown.document.plainText
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.internal.NameMap
import com.davils.kiro.ui.markdown.view.MarkdownStyle

private val Breaks: Set<String> = setOf("<br>", "<br/>", "<br />")

internal class InlineWriter(
    private val rendering: Rendering,
    private val drawings: Map<Int, InlineDrawing>,
    private val numbers: NameMap<Int>,
    private val reference: (number: Int) -> String,
) {
    private val builder = AnnotatedString.Builder()

    private var place: Int = 0
    private val collected = mutableListOf<TextLink>()
    private val boxed = mutableMapOf<String, InlineTextContent>()
    private val places = mutableListOf<TextRange>()
    private val style: MarkdownStyle = rendering.style
    private val struck = SpanStyle(textDecoration = TextDecoration.LineThrough)
    private val code = SpanStyle(
        color = style.prose.codeColor,
        fontFamily = style.prose.codeFamily,
        background = style.prose.codeBackground,
    )

    val links: List<TextLink> get() = collected.toList()

    val boxes: Map<String, InlineTextContent> get() = boxed.toMap()

    val boxRanges: List<TextRange> get() = places.toList()

    fun build(): AnnotatedString = builder.toAnnotatedString()

    fun write(content: List<MarkdownInline>) {
        content.forEach { inline ->
            val drawing = drawings[place]
            place += 1
            if (drawing != null) place += flat(childrenOf(inline)).size
            if (drawing != null) draw(drawing)
            if (drawing == null) write(inline)
        }
    }

    private fun draw(drawing: InlineDrawing) {
        when (drawing) {
            is InlineDrawing.Text -> builder.append(drawing.text)
            is InlineDrawing.Box -> box(drawing)
        }
    }

    private fun box(box: InlineDrawing.Box) {
        val id = boxed.size.toString()
        val start = builder.length
        boxed[id] = InlineTextContent(placeholder = box.placeholder) { _ -> box.content() }
        builder.appendInlineContent(id = id, alternateText = box.description.ifEmpty { " " })
        places += TextRange(start = start, end = builder.length)
    }

    private fun write(inline: MarkdownInline) {
        when (inline) {
            is MarkdownInline.Text -> builder.append(inline.text)
            is MarkdownInline.Strong -> styled(SpanStyle(fontWeight = style.prose.strongWeight), inline.content)
            is MarkdownInline.Emphasis -> styled(SpanStyle(fontStyle = FontStyle.Italic), inline.content)
            is MarkdownInline.Strikethrough -> styled(struck, inline.content)
            is MarkdownInline.Code -> builder.withStyle(code) { append(inline.text) }
            is MarkdownInline.Link -> link(inline)
            is MarkdownInline.Image -> builder.append(inline.description)
            is MarkdownInline.Html -> html(inline.text)
            is MarkdownInline.FootnoteReference -> reference(inline)
            is MarkdownInline.LineBreak -> builder.append('\n')
            is MarkdownInline.SoftBreak -> builder.append(' ')
            is MarkdownInline.Custom -> source(inline.source)
        }
    }

    private fun styled(span: SpanStyle, content: List<MarkdownInline>) {
        builder.withStyle(span) { write(content) }
    }

    private fun html(text: String) {
        val isBreak = text.lowercase() in Breaks
        if (isBreak) builder.append('\n')
        if (!isBreak) source(text)
    }

    private fun source(text: String) {
        val span = SpanStyle(color = style.sourceColor, fontFamily = style.sourceStyle.fontFamily)
        builder.withStyle(span) { append(text) }
    }

    private fun link(link: MarkdownInline.Link) {
        val click = rendering.clickOf(link.destination) ?: return write(link.content)
        val start = builder.length
        val span = SpanStyle(color = style.prose.linkColor, textDecoration = TextDecoration.Underline)
        styled(span = span, content = link.content)
        val label = link.content.plainText().ifBlank { link.title ?: link.destination }
        collected += TextLink(start = start, end = builder.length, label = label, onClick = click)
    }

    private fun reference(inline: MarkdownInline.FootnoteReference) {
        val number = numbers[inline.label]
        val click = rendering.clickOf("#${Anchors.FOOTNOTE}${inline.label}")
        if (number == null || click == null) return
        val start = builder.length
        builder.withStyle(style.referenceStyle) { append(number.toString()) }
        collected += TextLink(start = start, end = builder.length, label = reference(number), onClick = click)
    }
}
