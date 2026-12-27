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

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.ListItem
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.fixture.documentOf
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.fixture.read
import com.davils.kiro.ui.markdown.parser.internal.Reading
import com.davils.kore.core.outcome.getOrElse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe

private const val COUNT: Int = 12_000

private const val HALF: Int = Limits.BLOCKS / 2

private const val PART: Int = 4_999

private const val CODE: String = "- not an item"

private val items: String = List(COUNT) { index -> "${index + 1}. item" }.joinToString("\n")

private fun lastItemOf(blocks: List<MarkdownBlock>): ListItem {
    val lists = blocks.filterIsInstance<MarkdownBlock.Listing>()
    return lists.last().items.last()
}

class LongBlockTest : FunSpec({
    context("a block with more in it than one may hold") {
        test("goes on as another list, with every item and its number") {
            val lists = documentOf(items).blocks.filterIsInstance<MarkdownBlock.Listing>()

            lists.size shouldBeGreaterThan 1
            lists.sumOf { list -> list.items.size } shouldBe COUNT
            lists.forEach { list -> list.items.size shouldBeLessThanOrEqual Limits.BLOCKS }
            lists.zipWithNext { list, next -> next.start shouldBe list.start?.plus(list.items.size) }
        }

        test("goes on as another quote") {
            val quotes = documentOf(lines("> text", ">", "").repeat(COUNT)).blocks

            quotes.filterIsInstance<MarkdownBlock.Quote>().sumOf { quote -> quote.blocks.size } shouldBe COUNT
            quotes.size shouldBeGreaterThan 1
        }

        test("does not end inside a block of code or a table") {
            for (count in HALF - 2..HALF + 2) {
                val before = "- item\n".repeat(count)
                val code = documentOf(lines("$before- ```", "  $CODE", "  $CODE", "  ```", "", "end")).blocks
                val table = documentOf(lines("$before- a | b", "  --|--", "  1 | 2", "  3 | 4", "", "end")).blocks

                val last = lastItemOf(code)
                (last.blocks.single() as MarkdownBlock.Code).code shouldBe lines(CODE, CODE)
                code.last().let { end -> end is MarkdownBlock.Paragraph } shouldBe true
                val rows = lastItemOf(table)
                (rows.blocks.last() as? MarkdownBlock.Table)?.rows.orEmpty() shouldHaveSize 2
            }
        }

        test("reads in parts as on its own") {
            val parser = MarkdownParser()
            val reading = Reading(parser)
            val chunks = items.chunked(PART)

            chunks.indices.forEach { index ->
                val read = reading.append(chunks[index]).getOrElse { failure -> error(failure) }
                read shouldBe parser.read(chunks.take(index + 1).joinToString(""))
                read.blocks.shouldNotBeEmpty()
            }
        }
    }
})
