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

package com.davils.kiro.ui.markdown.parser.internal

import com.davils.kiro.ui.markdown.document.CalloutKind
import com.davils.kiro.ui.markdown.document.Footnote
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.SourceRange
import com.davils.kiro.ui.markdown.document.TableCell
import com.davils.kiro.ui.markdown.parser.internal.block.BlockNode
import com.davils.kiro.ui.markdown.parser.internal.block.CustomNode
import com.davils.kiro.ui.markdown.parser.internal.block.DocumentNode
import com.davils.kiro.ui.markdown.parser.internal.block.FencedCodeNode
import com.davils.kiro.ui.markdown.parser.internal.block.FootnoteNode
import com.davils.kiro.ui.markdown.parser.internal.block.HeadingNode
import com.davils.kiro.ui.markdown.parser.internal.block.HtmlNode
import com.davils.kiro.ui.markdown.parser.internal.block.IndentedCodeNode
import com.davils.kiro.ui.markdown.parser.internal.block.ItemNode
import com.davils.kiro.ui.markdown.parser.internal.block.ListNode
import com.davils.kiro.ui.markdown.parser.internal.block.ParagraphNode
import com.davils.kiro.ui.markdown.parser.internal.block.QuoteNode
import com.davils.kiro.ui.markdown.parser.internal.block.RuleNode
import com.davils.kiro.ui.markdown.parser.internal.block.TableNode
import com.davils.kiro.ui.markdown.parser.internal.inline.InlineParser
import com.davils.kiro.ui.markdown.parser.internal.inline.InlineRules

private val Callouts: Map<String, CalloutKind> = CalloutKind.entries.associateBy { kind ->
    "[!${kind.name.uppercase()}]"
}

private val Checks: Map<String, Boolean> = mapOf("[ ]" to false, "[x]" to true, "[X]" to true)

internal class BlockBuilder(private val rules: InlineRules) {
    val footnotes: List<Footnote>
        field = mutableListOf()

    fun build(nodes: List<BlockNode>): List<MarkdownBlock> = nodes.mapNotNull(::blockOf)

    private fun blockOf(node: BlockNode): MarkdownBlock? = when (node) {
        is ParagraphNode -> paragraphOf(node = node, text = node.text)
        is HeadingNode -> headingOf(node)
        is QuoteNode -> quoteOf(node)
        is ListNode -> listingOf(node)
        is TableNode -> tableOf(node)
        is FootnoteNode -> null.also { note(node) }
        is DocumentNode, is ItemNode -> null
        is FencedCodeNode, is IndentedCodeNode, is HtmlNode, is RuleNode, is CustomNode -> sourceOf(node)
    }

    private fun headingOf(node: HeadingNode): MarkdownBlock =
        MarkdownBlock.Heading(level = node.level, content = inlinesOf(node.text.trim()), range = rangeOf(node))

    private fun sourceOf(node: BlockNode): MarkdownBlock? = when (node) {
        is FencedCodeNode -> MarkdownBlock.Code(code = node.code, info = node.fence.info, range = rangeOf(node))
        is IndentedCodeNode -> MarkdownBlock.Code(code = node.code, info = "", range = rangeOf(node))
        is HtmlNode -> MarkdownBlock.Html(text = node.html, range = rangeOf(node))
        is RuleNode -> MarkdownBlock.Rule(rangeOf(node))
        is CustomNode -> node.block ?: plainOf(text = node.source, node = node)
        is ParagraphNode, is HeadingNode, is QuoteNode, is ListNode -> null
        is TableNode, is FootnoteNode, is DocumentNode, is ItemNode -> null
    }

    private fun paragraphOf(node: ParagraphNode, text: String): MarkdownBlock? {
        val content = text.trim(' ', '\t', '\n')
        if (content.isEmpty()) return null
        return MarkdownBlock.Paragraph(content = inlinesOf(content), range = rangeOf(node))
    }

    private fun plainOf(text: String, node: BlockNode): MarkdownBlock =
        MarkdownBlock.Paragraph(content = listOf(MarkdownInline.Text(text)), range = rangeOf(node))

    private fun quoteOf(node: BlockNode): MarkdownBlock {
        val first = node.children.firstOrNull() as? ParagraphNode
        val source = first?.text.orEmpty()
        val mark = source.substringBefore('\n').trim()
        val kind = Callouts[mark.uppercase()].takeIf { rules.isGitHub }
        val isEmpty = source.trim() == mark && node.children.size == 1
        if (kind == null || first == null || isEmpty) {
            return MarkdownBlock.Quote(blocks = build(node.children), range = rangeOf(node))
        }
        val text = first.text.substringAfter(delimiter = '\n', missingDelimiterValue = "")
        val blocks = listOfNotNull(paragraphOf(node = first, text = text)) + build(node.children.drop(1))
        return MarkdownBlock.Callout(kind = kind, blocks = blocks, range = rangeOf(node))
    }

    private fun listingOf(node: ListNode): MarkdownBlock = MarkdownBlock.Listing(
        items = node.children.map(::itemOf),
        start = node.marker.number,
        isTight = node.isTight,
        range = rangeOf(node),
    )

    private fun itemOf(node: BlockNode): ListItem {
        val first = node.children.firstOrNull() as? ParagraphNode
        val text = first?.text.orEmpty()
        val rest = text.drop(MARK)
        val isTask = rules.isGitHub && rest.firstOrNull()?.isWhitespace() == true && rest.isNotBlank()
        val isChecked = Checks[text.take(MARK)].takeIf { isTask }
        if (first == null || isChecked == null) {
            return ListItem(blocks = build(node.children), isChecked = null, range = rangeOf(node))
        }
        val blocks = listOfNotNull(paragraphOf(node = first, text = rest)) + build(node.children.drop(1))
        return ListItem(blocks = blocks, isChecked = isChecked, range = rangeOf(node))
    }

    private fun tableOf(node: TableNode): MarkdownBlock = MarkdownBlock.Table(
        columns = node.columns,
        header = node.header.map(::cellOf),
        rows = node.rows.map { row -> row.map(::cellOf) },
        range = rangeOf(node),
    )

    private fun cellOf(text: String): TableCell = TableCell(inlinesOf(text))

    private fun note(node: FootnoteNode) {
        footnotes += Footnote(label = node.label, blocks = build(node.children), range = rangeOf(node))
    }

    private fun inlinesOf(text: String): List<MarkdownInline> = InlineParser(text = text, rules = rules).parse()

    private fun rangeOf(node: BlockNode): SourceRange = SourceRange(start = node.start, end = node.end)

    private companion object {
        private const val MARK: Int = 3
    }
}
