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

package com.davils.kiro.ui.math.markdown

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.math.fixture.lines
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private val parser = MarkdownParser(listOf(markdownFormulas()))

private fun blocksOf(text: String): List<MarkdownBlock> = checkNotNull(parser.parse(text).getOrNull()).blocks

private fun partsOf(text: String): List<FormulaPart> {
    val paragraph = blocksOf(text).single() as? MarkdownBlock.Paragraph
    return paragraph?.content.orEmpty().filterIsInstance<FormulaPart>()
}

private fun formulasOf(text: String): List<String> = partsOf(text).map { part -> part.formula }

class FormulaSyntaxTest : FunSpec({
    context("in a text") {
        test("dollar signs and brackets behind a backslash hold a formula") {
            formulasOf($$$"""a $x^2$, \(y\) and $$ z $$""") shouldContainExactly listOf("x^2", "y", "z")
            partsOf($$"""\[a\] $b$""").map { part -> part.isDisplay } shouldContainExactly listOf(true, false)
        }

        test("a formula keeps its underscores, stars and dollar signs behind a backslash") {
            formulasOf($$$"""$a_1 * b_2 \$$""") shouldContainExactly listOf("""a_1 * b_2 \$""")
        }

        test("prices, spaces and lonely signs are no formula") {
            formulasOf("5$ and 6$ or $ 7 $").shouldBeEmpty()
            formulasOf("from $5 to $6").shouldBeEmpty()
            formulasOf("""$$ and \( and $""").shouldBeEmpty()
        }
    }

    context("on lines of its own") {
        test("a formula goes from one mark to the other") {
            val [first, second] = blocksOf(lines("$$", "a", "", "b", "$$", "", """\[ c""", """\]"""))
            (first as? FormulaBlock)?.formula shouldBe "a\n\nb"
            (second as? FormulaBlock)?.formula shouldBe "c"
        }

        test("a formula without an end stays a text") {
            val block = blocksOf("$$\na").single() as? MarkdownBlock.Paragraph
            block?.content shouldBe listOf(MarkdownInline.Text("$$\na"))
        }
    }
})
