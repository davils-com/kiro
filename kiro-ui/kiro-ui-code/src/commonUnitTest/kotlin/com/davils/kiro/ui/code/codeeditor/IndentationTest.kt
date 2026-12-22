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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.ui.text.TextRange
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INDENTED: String = "  a\n  b"
private const val UNIT: String = "  "
private const val TWO_LINES: String = "a\nb"
private const val THIRD: Int = 3

private fun IndentEdit.shown(): String = "$text|${selection.start}-${selection.end}"

class IndentationTest : FunSpec({
    val indentation = Indentation(unit = UNIT)

    test("inserts the indent at the cursor") {
        indentation.indented(text = "ab", selection = TextRange(index = 1)).shown() shouldBe "a  b|3-3"
    }

    test("indents every selected line but one the selection only touches at its start") {
        indentation.indented(text = TWO_LINES, selection = TextRange(start = 0, end = THIRD)).shown() shouldBe
            "  a\n  b|2-7"
        indentation.indented(text = TWO_LINES, selection = TextRange(start = 0, end = 2)).shown() shouldBe
            "  a\nb|2-4"
    }

    test("takes the indent away from the line of the cursor") {
        indentation.outdented(text = "x\n   b", selection = TextRange(index = 5)).shown() shouldBe "x\n b|3-3"
        indentation.outdented(text = "\tb", selection = TextRange(index = 0)).shown() shouldBe "b|0-0"
        indentation.outdented(text = " b", selection = TextRange(index = 1)).shown() shouldBe "b|0-0"
        indentation.outdented(text = "b", selection = TextRange(index = 1)).shown() shouldBe "b|1-1"
    }

    test("keeps the direction and the lines of a selection") {
        indentation.indented(text = TWO_LINES, selection = TextRange(start = THIRD, end = 0)).shown() shouldBe
            "  a\n  b|7-2"
        indentation.outdented(text = INDENTED, selection = TextRange(start = 7, end = THIRD)).shown() shouldBe
            "a\nb|3-1"
        indentation.outdented(text = INDENTED, selection = TextRange(start = 2, end = 5)).shown() shouldBe
            "a\nb|0-2"
    }

    test("takes the indent away from every selected line") {
        indentation.outdented(text = INDENTED, selection = TextRange(start = THIRD, end = 7)).shown() shouldBe
            "a\nb|1-3"
    }
})
