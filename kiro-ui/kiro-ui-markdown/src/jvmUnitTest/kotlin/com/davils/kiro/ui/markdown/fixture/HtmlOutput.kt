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

import com.davils.kiro.ui.markdown.document.ColumnAlignment
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.TableCell

private const val SAFE: String = ";/?:@&=+$,-_.!~*'()#%"

internal class HtmlOutput {
    private val out = StringBuilder()

    fun of(document: MarkdownDocument): String {
        document.blocks.forEach { block -> block(block = block, isTight = false) }
        return out.toString().trimEnd('\n')
    }

    private fun line() {
        if (out.isNotEmpty() && out.last() != '\n') out.append('\n')
    }

    private fun block(block: MarkdownBlock, isTight: Boolean) {
        when (block) {
            is MarkdownBlock.Paragraph -> paragraph(block = block, isTight = isTight)
            is MarkdownBlock.Heading -> element("h${block.level}") { inlines(block.content) }
            is MarkdownBlock.Code -> code(block)
            is MarkdownBlock.Quote -> container("blockquote") { block.blocks.forEach { inner -> block(inner, false) } }
            is MarkdownBlock.Callout -> container("aside") { block.blocks.forEach { inner -> block(inner, false) } }
            is MarkdownBlock.Listing -> listing(block)
            is MarkdownBlock.Table -> table(block)
            is MarkdownBlock.Rule -> raw("<hr />")
            is MarkdownBlock.Html -> raw(block.text)
            is MarkdownBlock.Custom -> raw(block.source)
        }
    }

    private fun raw(text: String) {
        line()
        out.append(text)
        line()
    }

    private fun element(name: String, content: () -> Unit) {
        line()
        out.append("<$name>")
        content()
        out.append("</${name.substringBefore(' ')}>")
        line()
    }

    private fun container(name: String, content: () -> Unit) {
        raw("<$name>")
        content()
        raw("</${name.substringBefore(' ')}>")
    }

    private fun paragraph(block: MarkdownBlock.Paragraph, isTight: Boolean) {
        if (isTight) return inlines(block.content)
        element("p") { inlines(block.content) }
    }

    private fun code(block: MarkdownBlock.Code) {
        val language = block.language?.let { name -> " class=\"language-${escaped(name)}\"" }.orEmpty()
        val end = "\n".takeIf { block.code.isNotEmpty() }.orEmpty()
        raw("<pre><code$language>${escaped(block.code)}$end</code></pre>")
    }

    private fun listing(block: MarkdownBlock.Listing) {
        val first = block.start ?: 1
        val start = " start=\"$first\"".takeIf { first != 1 }.orEmpty()
        container("ul".takeIf { block.start == null } ?: "ol$start") {
            block.items.forEach { item -> item(item = item, isTight = block.isTight) }
        }
    }

    private fun item(item: ListItem, isTight: Boolean) {
        line()
        out.append("<li>")
        val checked = "checked=\"\" ".takeIf { item.isChecked == true }.orEmpty()
        if (item.isChecked != null) out.append("""<input ${checked}disabled="" type="checkbox"> """)
        item.blocks.forEachIndexed { index, block ->
            if (index > 0) line()
            block(block = block, isTight = isTight)
        }
        out.append("</li>")
        line()
    }

    private fun table(block: MarkdownBlock.Table) {
        container("table") {
            container("thead") { row(name = "th", cells = block.header, columns = block.columns) }
            if (block.rows.isNotEmpty()) {
                container("tbody") {
                    block.rows.forEach { cells -> row(name = "td", cells = cells, columns = block.columns) }
                }
            }
        }
    }

    private fun row(name: String, cells: List<TableCell>, columns: List<ColumnAlignment>) {
        container("tr") {
            columns.forEachIndexed { index, column ->
                val side = mapOf(
                    ColumnAlignment.Start to " align=\"left\"",
                    ColumnAlignment.Center to " align=\"center\"",
                    ColumnAlignment.End to " align=\"right\"",
                )
                element("$name${side[column].orEmpty()}") { inlines(cells.getOrNull(index)?.content.orEmpty()) }
            }
        }
    }

    private fun inlines(content: List<MarkdownInline>) {
        content.forEach(::inline)
    }

    private fun span(open: String, close: String, content: List<MarkdownInline>) {
        out.append(open)
        inlines(content)
        out.append(close)
    }

    private fun inline(inline: MarkdownInline) {
        when (inline) {
            is MarkdownInline.Text -> out.append(escaped(inline.text))
            is MarkdownInline.Strong -> span(open = "<strong>", close = "</strong>", content = inline.content)
            is MarkdownInline.Emphasis -> span(open = "<em>", close = "</em>", content = inline.content)
            is MarkdownInline.Strikethrough -> span(open = "<del>", close = "</del>", content = inline.content)
            is MarkdownInline.Code -> out.append("<code>${escaped(inline.text)}</code>")
            is MarkdownInline.Link -> link(inline)
            is MarkdownInline.Image -> image(inline)
            is MarkdownInline.Html -> out.append(inline.text)
            is MarkdownInline.FootnoteReference -> out.append("[${inline.label}]")
            is MarkdownInline.LineBreak -> out.append("<br />\n")
            is MarkdownInline.SoftBreak -> out.append("\n")
            is MarkdownInline.Custom -> out.append(inline.source)
        }
    }

    private fun link(link: MarkdownInline.Link) {
        val open = "<a href=\"${address(link.destination)}\"${titleOf(link.title)}>"
        span(open = open, close = "</a>", content = link.content)
    }

    private fun image(image: MarkdownInline.Image) {
        val source = address(image.destination)
        out.append("""<img src="$source" alt="${escaped(image.description)}"${titleOf(image.title)} />""")
    }

    private fun titleOf(title: String?): String = title?.let { text -> " title=\"${escaped(text)}\"" }.orEmpty()

    private fun address(destination: String): String {
        val encoded = destination.encodeToByteArray().joinToString(separator = "") { byte ->
            val code = byte.toInt() and 0xFF
            val character = code.toChar()
            val isSafe = code < 0x80 && (character.isLetterOrDigit() || character in SAFE)
            val digits = code.toString(16).padStart(length = 2, padChar = '0')
            character.toString().takeIf { isSafe } ?: "%${digits.uppercase()}"
        }
        return escaped(encoded)
    }

    private fun escaped(text: String): String {
        val entities = mapOf('&' to "&amp;", '<' to "&lt;", '>' to "&gt;", '"' to "&quot;")
        return text.map { character -> entities[character] ?: character.toString() }.joinToString(separator = "")
    }
}
