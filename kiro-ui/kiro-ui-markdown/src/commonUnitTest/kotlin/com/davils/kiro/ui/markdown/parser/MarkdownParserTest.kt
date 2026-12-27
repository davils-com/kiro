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
import com.davils.kiro.ui.markdown.document.CalloutKind
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.plainText
import com.davils.kiro.ui.markdown.fixture.cells
import com.davils.kiro.ui.markdown.fixture.documentOf
import com.davils.kiro.ui.markdown.fixture.emptyTable
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.fixture.read
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val PLAIN: String = "http"
private const val TABLES: Int = 6

private fun blockOf(text: String): MarkdownBlock = documentOf(text).blocks.single()

private fun sourcesOf(text: String): List<String> = documentOf(text).blocks.map { block ->
    text.substring(startIndex = block.range.start, endIndex = block.range.end)
}

private fun links(text: String): List<String> {
    val paragraph = documentOf(text).blocks.single() as MarkdownBlock.Paragraph
    return paragraph.content.filterIsInstance<MarkdownInline.Link>().map { link -> link.destination }
}

private fun String.indented(first: String, rest: String): String {
    val shown = split("\n").mapIndexed { index, line -> (first.takeIf { index == 0 } ?: rest) + line }
    return shown.joinToString("\n")
}

private val places: Map<String, (String) -> String> = mapOf(
    "one after another" to { text -> text },
    "in a quote" to { text -> text.indented(first = "> ", rest = "> ") },
    "in a callout" to { text -> "> [!NOTE]\n" + text.indented(first = "> ", rest = "> ") },
    "in a list" to { text -> text.indented(first = "- ", rest = "  ") },
    "in a footnote" to { text -> "a[^a]\n\n" + text.indented(first = "[^a]: ", rest = "    ") },
)

class MarkdownParserTest : FunSpec({
    context("ranges") {
        test("say where each block stands in the source") {
            val source = lines("# Title", "", "Some", "text", "", "- one", "- two")
            val text = source.replace(oldValue = "\n", newValue = "\r\n")
            val parts = sourcesOf(text)

            parts shouldContainExactly listOf("# Title", "Some\r\ntext", "- one\r\n- two")
        }

        test("split a table from the paragraph before it") {
            val text = lines("Text", "| a |", "|---|", "| b |")
            val parts = sourcesOf(text)

            parts shouldContainExactly listOf("Text", "| a |\n|---|\n| b |")
        }
    }

    context("callouts") {
        test("are quotes whose first line names their kind") {
            val callout = documentOf(lines("> [!warning]", "> Hot *surface*", ">", "> - gloves")).blocks.single()

            callout.shouldBeInstanceOf<MarkdownBlock.Callout>().kind shouldBe CalloutKind.Warning
            callout.blocks.size shouldBe 2
        }

        test("stay quotes without a text, with another text on the line and in CommonMark") {
            blockOf("> [!NOTE]").shouldBeInstanceOf<MarkdownBlock.Quote>()
            blockOf("> [!NOTE] x\n> y").shouldBeInstanceOf<MarkdownBlock.Quote>()
            val parser = MarkdownParser(dialect = MarkdownDialect.CommonMark)
            val block = parser.read("> [!NOTE]\n> x").blocks.single()
            block.shouldBeInstanceOf<MarkdownBlock.Quote>()
        }
    }

    context("footnotes") {
        val references = lines("A[^b] and[^a], again[^b], none[^c].", "", "[^a]: First", "")
        val text = lines("$references[^b]: Second[^d]", "", "    More", "[^d]: Deep", "[^e]: Unused")

        test("are listed in the order of their first reference, and only when something refers to them") {
            documentOf(text).footnotes.map { note -> note.label } shouldContainExactly listOf("^B", "^A", "^D")
        }

        test("hold several blocks") {
            val note = documentOf(text).footnotes.first()
            note.blocks.size shouldBe 2
        }

        test("leave a reference without a footnote as text") {
            val paragraph = documentOf(text).blocks.single() as MarkdownBlock.Paragraph

            paragraph.content.plainText() shouldBe "A and, again, none[^c]."
        }
    }

    context("addresses without a mark") {
        test("are links up to the punctuation behind them") {
            links("See https://kiro.dev/a_(b)). Or www.kiro.dev, or HTTP://X.Y/?a&amp;") shouldContainExactly
                listOf("https://kiro.dev/a_(b)", "$PLAIN://www.kiro.dev", "HTTP://X.Y/?a")
        }

        test("are links inside brackets that are none, and mails too") {
            links("[see https://a.b/c] me+you@a-b.dev. x@y") shouldContainExactly
                listOf("https://a.b/c", "mailto:me+you@a-b.dev")
        }

        test("are text when they are no address") {
            links("x$PLAIN://a.b www. www.a_b.c $PLAIN:// ftp://_ a@b@ @c.d w h f").shouldBeEmpty()
        }
    }

    context("front matter") {
        val text = lines("---", "title: Kiro", "---", "# Kiro")

        test("is apart from the blocks when the parser is asked for it") {
            val document = MarkdownParser(hasFrontMatter = true).read(text)

            document.frontMatter shouldBe "title: Kiro"
            val block = document.blocks.single()
            block.range.start shouldBe text.indexOf('#')
        }

        test("is a part of the document otherwise, and also without its end") {
            documentOf(text).frontMatter shouldBe null
            MarkdownParser(hasFrontMatter = true).read("---\ntitle").frontMatter shouldBe null
        }
    }

    context("limits") {
        test("a text that is too long is not read") {
            val result = MarkdownParser().parse("a".repeat(Limits.TEXT + 1))

            result shouldBe Outcome.Failure(MarkdownFailure.TooLong)
        }

        test("what is nested too deep is text") {
            val quote = documentOf(">".repeat(200) + "a").blocks.single()
            val depth = generateSequence(quote) { block ->
                (block as? MarkdownBlock.Quote)?.run { blocks.firstOrNull() }
            }
            val strong = documentOf("*a ".repeat(200) + "b*".repeat(200)).blocks.single()

            depth.count() shouldBe Limits.DEPTH + 1
            val paragraph = strong.shouldBeInstanceOf<MarkdownBlock.Paragraph>()
            paragraph.content.plainText() shouldNotBe ""
        }

        test("a table with too many columns is text and one with too many cells ends") {
            val wide = "|" + "a|".repeat(Limits.COLUMNS + 1)
            val rows = "| a |\n|---|\n" + "| b |\n".repeat(Limits.CELLS + 10)

            blockOf("$wide\n|" + "-|".repeat(Limits.COLUMNS + 1)).shouldBeInstanceOf<MarkdownBlock.Paragraph>()
            documentOf(rows).blocks.size shouldBe 2
        }

        places.forEach { [name, place] ->
            test("all tables of a document share its cells, also $name") {
                val text = place(emptyTable.repeat(TABLES))
                val cells = documentOf(text).cells()

                cells shouldBeGreaterThan Limits.CELLS
                cells shouldBeLessThanOrEqual Limits.DOCUMENT_CELLS + Limits.COLUMNS
            }
        }

        test("a table beyond the cells of a document is text") {
            val document = documentOf(emptyTable.repeat(TABLES) + lines("| last |", "|---|"))
            val last = document.blocks.last().shouldBeInstanceOf<MarkdownBlock.Paragraph>()

            last.content.plainText() shouldBe "| last | |---|"
        }
    }

    context("parser") {
        test("equals one that reads the same") {
            MarkdownParser() shouldBe MarkdownParser()
            MarkdownParser().hashCode() shouldBe MarkdownParser().hashCode()
            MarkdownParser(hasFrontMatter = true) shouldNotBe MarkdownParser()
            MarkdownParser().toString() shouldBe
                "MarkdownParser(extensions=[], dialect=GitHub, hasFrontMatter=false)"
        }
    }
})
