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

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.plainText
import com.davils.kiro.ui.markdown.extension.BlockSyntax
import com.davils.kiro.ui.markdown.extension.MarkdownExtension
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kiro.ui.markdown.fixture.Formula
import com.davils.kiro.ui.markdown.fixture.FormulaReader
import com.davils.kiro.ui.markdown.fixture.Mention
import com.davils.kiro.ui.markdown.fixture.MentionSyntax
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.fixture.read
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private val formulas = BlockSyntax { line ->
    check(line != "crash") { "This syntax breaks on purpose." }
    FormulaReader().takeIf { line == "$$" }
}

private fun reading(extension: MarkdownExtension, text: String): MarkdownDocument =
    MarkdownParser(listOf(extension)).read(text)

class ExtensionSyntaxTest : FunSpec({
    context("inline syntax") {
        val extension = markdownExtension("mention") { inline(MentionSyntax) }

        test("reads its parts, also inside other styles") {
            val paragraph = reading(extension = extension, text = "Hi **@ada**!").blocks.single()
            val strong = paragraph.shouldBeInstanceOf<MarkdownBlock.Paragraph>().content[1]

            strong.shouldBeInstanceOf<MarkdownInline.Strong>().content shouldContainExactly listOf(Mention("ada"))
        }

        test("leaves the text as it is where it breaks or reads nothing") {
            val paragraph = reading(extension = extension, text = "@ and ![a](b)").blocks.single()

            paragraph.shouldBeInstanceOf<MarkdownBlock.Paragraph>().content.plainText() shouldBe "@ and a"
        }
    }

    context("block syntax") {
        val extension = markdownExtension("formula") { block(formulas) }

        test("reads a block up to its end, up to a line it refuses and up to the end of the text") {
            val text = lines("text", "$$", "a", "", "b", "$$", "$$", "c", "stop", "", "> $$", "> d")
            val blocks = reading(extension = extension, text = text).blocks

            blocks.filterIsInstance<Formula>().map { formula -> formula.source } shouldContainExactly
                listOf(lines("$$", "a", "", "b", "$$"), "$$\nc")
            val quote = blocks.last().shouldBeInstanceOf<MarkdownBlock.Quote>()
            quote.blocks.single().shouldBeInstanceOf<Formula>()
        }

        test("shows the source of a block that breaks when it ends, and goes on where it breaks before") {
            val text = lines("$$", "bad", "$$", "", "crash", "", "$$", "x", "break")
            val blocks = reading(extension = extension, text = text).blocks

            val broken = blocks.first().shouldBeInstanceOf<MarkdownBlock.Paragraph>()
            broken.content.plainText() shouldBe "$$\nbad\n$$"
            blocks.drop(1).map { block -> block::class } shouldContainExactly
                listOf(MarkdownBlock.Paragraph::class, Formula::class, MarkdownBlock.Paragraph::class)
        }
    }

    context("transforms") {
        test("change the document, one after the other, and one that breaks changes nothing") {
            val extension = markdownExtension("short") {
                transform { document -> document.copy(blocks = document.blocks.drop(1)) }
                transform { _ -> error("This transform breaks on purpose.") }
                transform { document -> document.copy(frontMatter = document.blocks.size.toString()) }
            }

            reading(extension = extension, text = lines("a", "", "b", "", "c")).frontMatter shouldBe "2"
        }
    }
})
