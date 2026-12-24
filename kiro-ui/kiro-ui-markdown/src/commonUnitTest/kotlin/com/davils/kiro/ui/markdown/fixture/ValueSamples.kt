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

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.markdown.document.CalloutKind
import com.davils.kiro.ui.markdown.document.ColumnAlignment
import com.davils.kiro.ui.markdown.document.Footnote
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.OutlineEntry
import com.davils.kiro.ui.markdown.document.SourceRange
import com.davils.kiro.ui.markdown.document.TableCell
import com.davils.kiro.ui.markdown.editor.MarkdownEditorStyles
import com.davils.kiro.ui.markdown.view.LinkPolicy
import com.davils.kiro.ui.markdown.view.MarkdownActions
import com.davils.kiro.ui.markdown.view.MarkdownStyles

private const val LABEL: String = "note"
private val here = SourceRange(start = 0, end = 4)
private val there = SourceRange(start = 1, end = 4)
private val words: List<MarkdownInline> = listOf(MarkdownInline.Text("One"))
private val others: List<MarkdownInline> = listOf(MarkdownInline.Text("Two"))

private fun paragraph(content: List<MarkdownInline> = words): MarkdownBlock.Paragraph =
    MarkdownBlock.Paragraph(content = content, range = here)

private fun <T : Any> sampleOf(changed: T, make: () -> T): ValueSample {
    val value = make()
    val name = checkNotNull(value::class.simpleName)
    return ValueSample(name = name, value = value, copy = make(), changed = changed)
}

internal fun valueSamples(): List<ValueSample> =
    listOf(inlineSamples(), blockSamples(), documentSamples(), viewSamples()).flatten()

private fun inlineSamples(): List<ValueSample> = listOf(
    sampleOf(MarkdownInline.Text("Two")) { MarkdownInline.Text("One") },
    sampleOf(MarkdownInline.Strong(others)) { MarkdownInline.Strong(words) },
    sampleOf(MarkdownInline.Emphasis(others)) { MarkdownInline.Emphasis(words) },
    sampleOf(MarkdownInline.Strikethrough(others)) { MarkdownInline.Strikethrough(words) },
    sampleOf(MarkdownInline.Code("two")) { MarkdownInline.Code("one") },
    sampleOf(MarkdownInline.Link(destination = "/b", title = null, content = words)) {
        MarkdownInline.Link(destination = "/a", title = null, content = words)
    },
    sampleOf(MarkdownInline.Image(destination = "a.png", title = "A", description = "A")) {
        MarkdownInline.Image(destination = "a.png", title = null, description = "A")
    },
    sampleOf(MarkdownInline.Html("<i>")) { MarkdownInline.Html("<b>") },
    sampleOf(MarkdownInline.FootnoteReference("other")) { MarkdownInline.FootnoteReference(LABEL) },
    sampleOf(MarkdownInline.SoftBreak()) { MarkdownInline.LineBreak() },
    sampleOf(Mention("b")) { Mention("a") },
)

private fun blockSamples(): List<ValueSample> {
    val alignments = listOf(ColumnAlignment.End)
    val cells = listOf(TableCell(words))
    return listOf(
        sampleOf(MarkdownBlock.Heading(level = 2, content = words, range = here)) {
            MarkdownBlock.Heading(level = 1, content = words, range = here)
        },
        sampleOf(MarkdownBlock.Paragraph(content = words, range = there)) { paragraph() },
        sampleOf(MarkdownBlock.Code(code = "a", info = "kotlin", range = here)) {
            MarkdownBlock.Code(code = "a", info = "", range = here)
        },
        sampleOf(MarkdownBlock.Quote(blocks = listOf(paragraph(others)), range = here)) {
            MarkdownBlock.Quote(blocks = listOf(paragraph()), range = here)
        },
        sampleOf(MarkdownBlock.Callout(kind = CalloutKind.Tip, blocks = emptyList(), range = here)) {
            MarkdownBlock.Callout(kind = CalloutKind.Note, blocks = emptyList(), range = here)
        },
        sampleOf(MarkdownBlock.Listing(items = emptyList(), start = 1, isTight = true, range = here)) {
            MarkdownBlock.Listing(items = emptyList(), start = null, isTight = true, range = here)
        },
        sampleOf(MarkdownBlock.Table(columns = alignments, header = cells, rows = listOf(cells), range = here)) {
            MarkdownBlock.Table(columns = alignments, header = cells, rows = emptyList(), range = here)
        },
        sampleOf(MarkdownBlock.Rule(there)) { MarkdownBlock.Rule(here) },
        sampleOf(MarkdownBlock.Html(text = "<i>", range = here)) { MarkdownBlock.Html(text = "<b>", range = here) },
        sampleOf(Formula(source = "b", range = here)) { Formula(source = "a", range = here) },
    )
}

private fun documentSamples(): List<ValueSample> {
    val heading = MarkdownBlock.Heading(level = 1, content = words, range = here)
    val document = MarkdownDocument(blocks = listOf(heading))
    return listOf(
        sampleOf(there) { SourceRange(start = 0, end = 4) },
        sampleOf(TableCell(others)) { TableCell(words) },
        sampleOf(ListItem(blocks = listOf(paragraph()), isChecked = true, range = here)) {
            ListItem(blocks = listOf(paragraph()), isChecked = null, range = here)
        },
        sampleOf(Footnote(label = LABEL, blocks = emptyList(), range = here)) {
            Footnote(label = LABEL, blocks = listOf(paragraph()), range = here)
        },
        sampleOf(OutlineEntry(id = "two", text = "One", heading = heading)) {
            OutlineEntry(id = "one", text = "One", heading = heading)
        },
        sampleOf(document.copy(frontMatter = "a: b")) { document.copy() },
    )
}

private fun viewSamples(): List<ValueSample> {
    val style = MarkdownStyles.Default.resolve(Theme.light())
    val callout = checkNotNull(style.callouts[CalloutKind.Note])
    val editor = MarkdownEditorStyles.Default.resolve(Theme.light())
    return listOf(
        sampleOf(LinkPolicy(schemes = setOf("https"), isRelativeAllowed = true)) { LinkPolicy(setOf("HTTPS")) },
        sampleOf(MarkdownActions(links = LinkPolicy(emptySet()))) { MarkdownActions() },
        sampleOf(callout.copy(color = callout.background)) { callout.copy() },
        sampleOf(style.copy(imageGap = 1.dp)) { style.copy() },
        sampleOf(editor.copy(gap = 1.dp)) { editor.copy() },
    )
}
