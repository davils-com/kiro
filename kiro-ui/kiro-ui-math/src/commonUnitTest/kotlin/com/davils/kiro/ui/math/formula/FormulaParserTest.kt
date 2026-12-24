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

package com.davils.kiro.ui.math.formula

import com.davils.kiro.ui.math.Limits
import com.davils.kiro.ui.math.fixture.failureOf
import com.davils.kiro.ui.math.fixture.formulaOf
import com.davils.kiro.ui.math.fixture.spoken
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun FormulaFailureReason.at(position: Int): FormulaFailure = FormulaFailure(reason = this, position = position)

class FormulaParserTest : FunSpec({
    context("formulas") {
        test("take one sign or one group as an argument") {
            spoken("""\frac12""") shouldBe "1 over 2"
            spoken("""\frac{ab}c""") shouldBe "a b over c"
            spoken("x^12") shouldBe "x to the power of 1 2"
        }

        test("leave out spaces and comments") {
            spoken("a  b % a comment\n c") shouldBe "a b c"
            spoken("") shouldBe ""
        }

        test("keep the scripts of a letter together, in either order and behind primes") {
            spoken("x_i^2") shouldBe spoken("x^2_i")
            spoken("f''") shouldBe "f to the power of prime prime"
            spoken("f'^2") shouldBe "f to the power of prime 2"
        }

        test("know functions, operators and words") {
            spoken("""\sin x + \operatorname{rank} A""") shouldBe "sin x plus rank A"
            spoken("""\text{if {x} } y""") shouldBe "if {x}  y"
        }

        test("draw the lines of an environment, without an empty last one") {
            spoken("""\begin{matrix} 1 & 2 \\ 3 & 4 \\ \end{matrix}""") shouldBe "2 by 2 table: 1 2; 3 4"
            spoken("""\begin{array}{lr} 1 & 2 \end{array}""") shouldBe "1 by 2 table: 1 2"
        }

        test("equal another one of the same source") {
            formulaOf("a") shouldBe formulaOf("a")
            formulaOf("a").toString() shouldBe "ParsedFormula(source=a)"
        }
    }

    context("failures say what is wrong and where") {
        test("unknown commands and environments") {
            failureOf("""a \nothing""") shouldBe FormulaFailureReason.UnknownCommand.at(2)
            failureOf("""\begin{table}\end{table}""").reason shouldBe FormulaFailureReason.UnknownCommand
        }

        test("what is not finished") {
            val sources = listOf(
                """\frac{1}""",
                "{a",
                "x^",
                """\sqrt[3""",
                """\left( a""",
                """\text{a""",
                """\begin{matrix} a""",
                """\begin{matrix} a \end{cases}""",
            )
            sources.map { source -> failureOf(source).reason }.distinct() shouldBe
                listOf(FormulaFailureReason.Incomplete)
        }

        test("what does not belong there") {
            failureOf("a } b") shouldBe FormulaFailureReason.Unexpected.at(2)
            failureOf("a & b").reason shouldBe FormulaFailureReason.Unexpected
            failureOf("^1^2") shouldBe FormulaFailureReason.Unexpected.at(2)
            failureOf("""\left x \right)""").reason shouldBe FormulaFailureReason.Unexpected
        }

        test("what is too long, too deep or too wide") {
            failureOf("x".repeat(Limits.TEXT + 1)) shouldBe FormulaFailureReason.TooLong.at(Limits.TEXT)
            failureOf("{".repeat(Limits.DEPTH + 1)).reason shouldBe FormulaFailureReason.TooComplex
            val row = "&".repeat(Limits.COLUMNS)
            failureOf("""\begin{matrix} $row \end{matrix}""").reason shouldBe FormulaFailureReason.TooComplex
        }
    }

    test("no text of commands, groups and scripts breaks the parser") {
        val parts = """{ } ^ _ & \\ \frac \left( \right) \sqrt[ ] a '""".split(' ')
        val pairs = parts.flatMap { first -> parts.map { second -> first + second } }
        val pieces = pairs.flatMap { first -> parts.map { second -> first + second } }
        pieces.forEach { source -> FormulaParser.parse(source) }
    }
})
