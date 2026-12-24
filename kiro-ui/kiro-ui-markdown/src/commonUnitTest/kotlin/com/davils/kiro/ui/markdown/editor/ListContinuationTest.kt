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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.markdown.editor.internal.ListContinuation
import com.davils.kiro.ui.markdown.fixture.lines
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val ONE: String = "- one"
private const val ENTERED: String = "- one|"
private const val NEXT: String = "- |"
private const val SAID: String = "> one"

private fun continued(source: String): String? {
    val cursor = source.indexOf('|')
    val text = source.replace(oldValue = "|", newValue = "")
    val edit = ListContinuation.edited(text = text, selection = TextRange(cursor)) ?: return null
    val changed = text.replaceRange(startIndex = edit.start, endIndex = edit.end, replacement = edit.text)
    return changed.replaceRange(startIndex = edit.selection.start, endIndex = edit.selection.start, replacement = "|")
}

class ListContinuationTest : FunSpec({
    test("a list goes on with its mark, its next number and an open task") {
        continued(ENTERED) shouldBe lines(ONE, NEXT)
        continued("  * one|") shouldBe lines("  * one", "  * |")
        continued("9. one|") shouldBe lines("9. one", "10. |")
        continued("+ [x] one|") shouldBe lines("+ [x] one", "+ [ ] |")
        continued("- on|e") shouldBe lines("- on", "- |e")
    }

    test("a quote goes on, also with a list in it") {
        continued("> one|") shouldBe lines(SAID, "> |")
        continued("> > 1) one|") shouldBe lines("> > 1) one", "> > 2) |")
    }

    test("an empty point ends the list") {
        continued(lines(ONE, NEXT)) shouldBe lines(ONE, "|")
        continued(lines(SAID, "> |", "two")) shouldBe lines(SAID, "|", "two")
    }

    test("other lines, code and a selection stay as they are") {
        continued("one|").shouldBeNull()
        continued("# one|").shouldBeNull()
        continued("|- one").shouldBeNull()
        continued(lines("```", ENTERED)).shouldBeNull()
        continued(lines("```", "~~~", "```", ENTERED)) shouldBe lines("```", "~~~", "```", ONE, NEXT)
        ListContinuation.edited(text = ONE, selection = TextRange(start = 2, end = 4)).shouldBeNull()
    }
})
