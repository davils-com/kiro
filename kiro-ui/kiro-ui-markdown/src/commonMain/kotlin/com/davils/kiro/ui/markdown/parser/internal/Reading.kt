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

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.DocumentTransform
import com.davils.kiro.ui.markdown.document.Footnote
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.parser.MarkdownFailure
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.parser.internal.block.BlockNode
import com.davils.kiro.ui.markdown.parser.internal.block.BlockParser
import com.davils.kiro.ui.markdown.parser.internal.block.Definitions
import com.davils.kiro.ui.markdown.parser.internal.block.FootnoteNode
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome

internal class Reading(private val parser: MarkdownParser) {
    private val inlines = parser.extensions.flatMap { extension -> extension.inlines }
    private val transforms: List<DocumentTransform> = parser.extensions.flatMap { extension -> extension.transforms }
    private val blocks = BlockParser(
        syntaxes = parser.extensions.flatMap { extension -> extension.blocks },
        dialect = parser.dialect,
    )
    private val source = StringBuilder()
    private val done = mutableListOf<Section>()
    private val notes = mutableListOf<Section>()
    private var known = Definitions()
    private var head: FrontMatter = FrontMatter.unread(parser.hasFrontMatter)
    private var start: Int = 0

    val text: String get() = source.toString()

    fun append(more: String): Outcome<MarkdownDocument, MarkdownFailure> {
        if (source.length + more.length > Limits.TEXT) return Outcome.Failure(MarkdownFailure.TooLong)
        source.append(more)
        if (head.isPending) head = FrontMatter.of(source)
        val from = maxOf(a = start, b = head.end)
        val found = Definitions()
        val parsed = blocks.parse(source = source, range = from until source.length, definitions = found)
        val settled = parsed.settled.takeUnless { head.isPending } ?: 0
        val open = parsed.nodes.drop(settled)
        val next = open.firstOrNull()?.start ?: from
        settle(nodes = parsed.nodes.take(settled), range = from until next, hasDefinitions = !found.isEmpty)
        return Outcome.Success(document(open = open, definitions = known.and(found)))
    }

    private fun settle(nodes: List<BlockNode>, range: IntRange, hasDefinitions: Boolean) {
        if (nodes.isEmpty()) return
        if (hasDefinitions) {
            val found = Definitions()
            val _ = blocks.parse(source = source, range = range, definitions = found)
            known = known.and(found)
        }
        nodes.forEach { node -> listFor(node) += sectionOf(node) }
        start = range.last + 1
    }

    private fun listFor(node: BlockNode): MutableList<Section> = notes.takeIf { node is FootnoteNode } ?: done

    private fun sectionOf(node: BlockNode): Section = Section(node = node, syntaxes = inlines, dialect = parser.dialect)

    private fun document(open: List<BlockNode>, definitions: Definitions): MarkdownDocument {
        val [openNotes, openBlocks] = open.partition { node -> node is FootnoteNode }
        val sections = (done + openBlocks.map(::sectionOf)).map { section -> section.build(definitions) }
        val noted = (notes + openNotes.map(::sectionOf)).map { section -> section.build(definitions) }
        val document = MarkdownDocument(
            blocks = sections.flatMap { section -> section.blocks },
            footnotes = footnotesOf(sections = sections, noted = noted),
            frontMatter = head.text,
        )
        return transforms.fold(document) { current, transform ->
            isolated { transform.transform(current) }.getOrDefault(current)
        }
    }

    private fun footnotesOf(sections: List<BuiltSection>, noted: List<BuiltSection>): List<Footnote> {
        val all = (sections + noted).flatMap { section -> section.footnotes.map { note -> note to section } }
        val byLabel = all.asReversed().associateBy { [note, _] -> note.label }
        val references = sections.flatMap { section -> section.references }
        val order = references.distinct().toMutableList()
        val seen = order.toMutableSet()
        val visited = mutableSetOf<BuiltSection>()
        var index = 0
        while (index < order.size) {
            val section = byLabel[order[index]]?.run { second.takeIf(visited::add) }
            order += section?.references.orEmpty().filter(seen::add)
            index += 1
        }
        return order.mapNotNull { label -> byLabel[label]?.first }
    }
}
