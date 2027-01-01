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

package com.davils.kiro.platform.terminal

import com.davils.kiro.platform.terminal.cell.TerminalLink
import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.search.TerminalQuery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val LINES: Int = 5

private const val WORD: String = "word"

private fun cursor(column: Int): TerminalCursor = TerminalCursor(
    column = column,
    line = 1,
    shape = CursorShape.Block,
    isBlinking = false,
    isShown = true,
)

private fun shouldTellApart(make: () -> Any, other: Any) {
    make() shouldBe make()
    make().hashCode() shouldBe make().hashCode()
    make() shouldNotBe other
    make() shouldNotBe WORD
}

class TerminalEqualityTest : FunSpec({
    test("values are the same when they hold the same") {
        shouldTellApart(make = { TerminalSettings(historyLines = LINES) }, other = TerminalSettings())
        shouldTellApart(make = { KeyModifiers(isShift = true) }, other = KeyModifiers(isAlt = true))
        shouldTellApart(make = { cursor(column = 1) }, other = cursor(column = 2))
        shouldTellApart(make = { TerminalLink(WORD) }, other = TerminalLink(""))
        shouldTellApart(make = { TerminalQuery(WORD) }, other = TerminalQuery(WORD, isPattern = true))
    }

    test("values without words say what they hold") {
        val shown = listOf(TerminalSettings(historyLines = LINES), KeyModifiers(isShift = true), cursor(column = 1))
        shown.map { value -> "$value" } shouldBe listOf(
            "TerminalSettings(historyLines=5, cursorShape=Block)",
            "KeyModifiers(shift=true, alt=false, control=false, super=false)",
            "TerminalCursor(column=1, line=1, shape=Block, isShown=true)",
        )
    }
})
