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

package com.davils.kiro.ui.math.layout

import com.davils.kiro.ui.math.fixture.bars
import com.davils.kiro.ui.math.fixture.boxOf
import com.davils.kiro.ui.math.fixture.key
import com.davils.kiro.ui.math.fixture.middle
import com.davils.kiro.ui.math.fixture.shapes
import com.davils.kiro.ui.math.layout.internal.GlyphBook
import com.davils.kiro.ui.math.layout.internal.MathConstant
import com.davils.kiro.ui.math.layout.internal.PlacedBox
import com.davils.kiro.ui.math.tex.internal.MathLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val EXACT: Float = 0.0005f
private const val THIN: Float = 3f / 18f
private const val MEDIUM: Float = 4f / 18f
private const val THICK: Float = 5f / 18f
private const val ROWS: Int = 12
private const val TERMS: Int = 30
private const val PARTS: Int = 4
private const val CLOSE: Float = 0.05f
private const val WORD_WIDTH: Float = 0.5f
private const val FRACTION: String = """\frac{a}{b}"""
private const val PARENTHESIS: Int = '('.code

private fun shapesOf(source: String): List<PlacedBox> = boxOf(source).shapes()

private fun barOf(source: String): PlacedBox {
    val box = boxOf(source)
    return box.bars().single()
}

class MathLayoutTest : FunSpec({
    val axis = GlyphBook.constant(MathConstant.AxisHeight)

    context("space") {
        test("stands around relations and operators, and not in scripts") {
            val apart = boxOf("a").width + boxOf("=").width + boxOf("b").width
            boxOf("a=b").width shouldBe (apart + 2 * THICK).plusOrMinus(EXACT)

            val scale = GlyphBook.constant(MathConstant.ScriptPercentScaleDown)
            boxOf(source = "a=b", level = MathLevel.Script).width shouldBe (apart * scale).plusOrMinus(EXACT)
        }

        test("does not stand around a sign, only around an operation") {
            val minus = boxOf("-").width
            boxOf("-b").width shouldBe (minus + boxOf("b").width).plusOrMinus(EXACT)
            boxOf("a-b").width shouldBe
                (boxOf("a").width + minus + boxOf("b").width + 2 * MEDIUM).plusOrMinus(EXACT)
        }

        test("stands before the relation of an aligned line") {
            val plain = boxOf("""\begin{matrix} a \\ \end{matrix}""")
            val aligned = boxOf("""\begin{aligned} a &= b \end{aligned}""").shapes()
            plain.shapes() shouldHaveSize 1
            val [first, second] = aligned
            second.x - first.x - first.box.width shouldBe THICK.plusOrMinus(EXACT)
        }
    }

    context("fractions") {
        test("have their line on the axis and their parts centered above and below") {
            val [above, below] = boxOf("""\frac{a}{bbb}""").shapes()
            val line = barOf("""\frac{a}{bbb}""")
            line.y + line.box.height / 2 shouldBe axis.plusOrMinus(EXACT)
            above.y shouldBeGreaterThan line.y
            below.y shouldBeLessThan 0f
            above.middle shouldBe line.middle.plusOrMinus(EXACT)
        }

        test("are smaller in a line of text and without a line in a binomial") {
            val small = boxOf(source = FRACTION, level = MathLevel.Text)
            small.total shouldBeLessThan boxOf(FRACTION).total
            boxOf(source = """\dfrac{a}{b}""", level = MathLevel.Text).total shouldBe boxOf(FRACTION).total
            boxOf("""\binom{n}{k}""").bars() shouldHaveSize 0
        }
    }

    context("scripts") {
        test("are smaller, stand above and below and never touch") {
            val [base, above, below] = boxOf("x^a_b").shapes()
            above.y shouldBeGreaterThan 0f
            below.y shouldBeLessThan 0f
            above.x shouldBeGreaterThan base.x
            val gap = above.y - above.box.depth - below.y - below.box.height
            gap shouldBeGreaterThan GlyphBook.constant(MathConstant.SubSuperscriptGapMin) * (1f - EXACT) - EXACT
        }

        test("stand over and under a sum on its own, and beside it in a line of text") {
            val [sum, above, below] = boxOf("""\sum^a_b""").shapes()
            above.x shouldBeLessThan sum.x + sum.box.width
            below.y shouldBeLessThan sum.y - sum.box.depth
            val [small, beside] = boxOf(source = """\sum^a""", level = MathLevel.Text).shapes()
            beside.x shouldBeGreaterThan small.x + small.box.width - small.box.slant - EXACT
            val [other, moved] = boxOf(source = """\sum\limits^a""", level = MathLevel.Display).shapes()
            moved.x shouldBeLessThan other.x + other.box.width
            boxOf("""\sum\nolimits^a""").width shouldBeGreaterThan boxOf("""\sum\limits^a""").width
        }

        test("tuck the lower end of an integral in") {
            val [_, above, below] = boxOf("""\int^a_a""").shapes()
            below.x shouldBeLessThan above.x
        }
    }

    context("signs that grow") {
        test("cover what is between them, first in steps and then of parts") {
            val low = shapesOf("""\left( x \right)""")
            low.first().key() shouldBe PARENTHESIS
            val middle = shapesOf("""\left( \frac{a}{b} \right)""").first()
            middle.box.total shouldBeGreaterThan boxOf("(").total

            val rows = List(ROWS) { "a" }.joinToString(separator = """\\""")
            val tall = boxOf("""\begin{pmatrix} $rows \end{pmatrix}""")
            tall.shapes().size shouldBeGreaterThan ROWS + PARTS
            tall.height - axis shouldBe (tall.depth + axis).plusOrMinus(CLOSE)
        }

        test("leave out a side that is a point") {
            boxOf("""\left. x \right|""").shapes() shouldHaveSize 2
            boxOf("""\big.""").width shouldBe 0f
            boxOf("""\Bigg(""").total shouldBeGreaterThan boxOf("""\big(""").total
        }

        test("make a root as high as its content") {
            val root = boxOf("""\sqrt[3]{\frac{a}{b}}""")
            val line = root.bars().maxBy { bar -> bar.y }
            line.y shouldBeGreaterThan boxOf(FRACTION).height
            root.depth shouldBeGreaterThan boxOf(FRACTION).depth - EXACT
        }

        test("stretch over a long term") {
            val short = shapesOf("""\widehat{a}""").last()
            val long = shapesOf("""\widehat{abc}""").last()
            long.box.total shouldBeGreaterThan 0f
            (long.key() == short.key()) shouldBe false
            val term = List(TERMS) { "a" }.joinToString(separator = "+")
            boxOf("""\overbrace{$term}""").shapes().size shouldBeGreaterThan TERMS * 2 - 1 + PARTS
            boxOf("""\underbrace{a}""").depth shouldBeGreaterThan 0f
        }
    }

    context("decorations") {
        test("draw lines above, below and around") {
            barOf("""\overline{a}""").y shouldBeGreaterThan boxOf("a").height
            barOf("""\underline{a}""").y shouldBeLessThan 0f
            boxOf("""\boxed{a}""").bars() shouldHaveSize PARTS
        }

        test("keep the place of what is hidden and strike through what is not") {
            boxOf("""\phantom{abc}""").width shouldBe boxOf("abc").width
            boxOf("""\phantom{abc}""").shapes() shouldHaveSize 0
            boxOf("""\not=""").shapes() shouldHaveSize 2
        }

        test("place an accent over the middle of a letter, however high it is") {
            val [letter, accent] = boxOf("""\hat{x}""").shapes()
            accent.y shouldBe 0f
            shapesOf("""\hat{X}""").last().y shouldBeGreaterThan letter.y
        }
    }

    context("grids") {
        test("line their columns up as the environment says") {
            val [first, second] = boxOf("""\begin{array}{r} a \\ aaa \end{array}""").shapes()
            first.x shouldBeGreaterThan second.x
            val cells = shapesOf("""\begin{cases} a \\ aaa \end{cases}""").takeLast(PARTS)
            val [left, below] = cells
            left.x shouldBe below.x
        }
    }

    test("a change of the size counts until the next one or the end of its group") {
        val small = boxOf(source = FRACTION, level = MathLevel.Text)
        val large = boxOf(FRACTION)
        val mixed = boxOf("""\textstyle $FRACTION\displaystyle $FRACTION""")
        mixed.height shouldBe large.height.plusOrMinus(EXACT)
        mixed.width shouldBe (small.width + large.width + THIN).plusOrMinus(EXACT)
        boxOf("""{\textstyle\displaystyle\textstyle $FRACTION}""").height shouldBe small.height.plusOrMinus(EXACT)
        boxOf("""{\textstyle $FRACTION}$FRACTION""").height shouldBe large.height.plusOrMinus(EXACT)
        boxOf("""\textstyle""").width shouldBe 0f
        val sum = boxOf("a+b").width
        boxOf("""\displaystyle a+\textstyle b""").width shouldBe sum.plusOrMinus(EXACT)
    }

    test("words, spaces and signs without a glyph take the place they need") {
        boxOf("""\text{abcd}""").width shouldBe 2f
        boxOf("""\quad\!""").width shouldBe (1f - THIN).plusOrMinus(EXACT)
        boxOf("\u4E2D").width shouldBe WORD_WIDTH
        boxOf("""\limsup""").width shouldBeGreaterThan boxOf("""\sup""").width
    }
})
