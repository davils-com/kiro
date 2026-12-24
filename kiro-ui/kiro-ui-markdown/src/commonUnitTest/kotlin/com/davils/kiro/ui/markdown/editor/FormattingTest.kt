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
import com.davils.kiro.ui.markdown.editor.internal.Formatting
import com.davils.kiro.ui.markdown.editor.internal.TextEdit
import com.davils.kiro.ui.markdown.fixture.lines
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val START: Char = '«'
private const val END: Char = '»'
private const val FIRST: String = "«- one"
private const val LAST: String = "two»"
private const val BOTH: String = "***«word»***"
private const val TITLE: String = "Ti|tle"
private const val DONE: String = "- [x] two»"
private const val CURSOR: Char = '|'

private fun marked(text: String, edit: TextEdit): String {
    val changed = text.replaceRange(startIndex = edit.start, endIndex = edit.end, replacement = edit.text)
    val [from, to] = edit.selection.min to edit.selection.max
    val head = changed.substring(startIndex = 0, endIndex = from)
    if (edit.selection.collapsed) return head + CURSOR + changed.substring(to)
    return head + START + changed.substring(startIndex = from, endIndex = to) + END + changed.substring(to)
}

private fun MarkdownFormat.turns(source: String): String {
    val text = source.filterNot { character -> character in "$START$END$CURSOR" }
    val cursor = source.indexOf(CURSOR)
    val start = cursor.takeIf { index -> index >= 0 } ?: source.indexOf(START)
    val end = cursor.takeIf { index -> index >= 0 } ?: source.indexOf(END).dec()
    val selection = TextRange(start = start, end = end)
    return marked(text = text, edit = Formatting.edited(text = text, selection = selection, format = this))
}

class FormattingTest : FunSpec({
    context("marks in a text") {
        test("go around the selection without the space at its ends, and come off again") {
            MarkdownFormat.Bold.turns("a «word » b") shouldBe "a **«word»**  b"
            MarkdownFormat.Bold.turns("a **«word»** b") shouldBe "a «word» b"
            MarkdownFormat.Bold.turns("a «**word**» b") shouldBe "a «word» b"
            MarkdownFormat.Strikethrough.turns("«word»") shouldBe "~~«word»~~"
        }

        test("go around the word of the cursor, or around the cursor where there is no word") {
            MarkdownFormat.Italic.turns("a wo|rd b") shouldBe "a *wo|rd* b"
            MarkdownFormat.Italic.turns("a *wo|rd* b") shouldBe "a wo|rd b"
            MarkdownFormat.Bold.turns("a | b") shouldBe "a **|** b"
            MarkdownFormat.Bold.turns("a **|** b") shouldBe "a | b"
        }

        test("tell strong text from emphasized text") {
            MarkdownFormat.Italic.turns("**«word»**") shouldBe BOTH
            MarkdownFormat.Italic.turns(BOTH) shouldBe "**«word»**"
            MarkdownFormat.Bold.turns(BOTH) shouldBe "*«word»*"
        }

        test("of code are longer than those inside it") {
            MarkdownFormat.Code.turns("«a»") shouldBe "`«a»`"
            MarkdownFormat.Code.turns("`«a»`") shouldBe "«a»"
            MarkdownFormat.Code.turns("«a `b` c»") shouldBe "``«a `b` c»``"
            MarkdownFormat.Code.turns("«`b`»") shouldBe "`` «`b`» ``"
        }

        test("of a link select what is missing") {
            MarkdownFormat.Link.turns("read «this»") shouldBe "read [this](«https://»)"
            MarkdownFormat.Link.turns("read |") shouldBe "read [](«https://»)"
            MarkdownFormat.Link.turns("read «https://kiro.dev»") shouldBe "read [|](https://kiro.dev)"
        }
    }

    context("marks of lines") {
        test("of a heading go one level down and off again") {
            MarkdownFormat.Heading.turns(TITLE) shouldBe "# Ti|tle"
            MarkdownFormat.Heading.turns("# Ti|tle") shouldBe "## Ti|tle"
            MarkdownFormat.Heading.turns("### Ti|tle") shouldBe TITLE
            MarkdownFormat.Heading.turns("###### Ti|tle") shouldBe TITLE
        }

        test("of a list go on every line that has text, replace each other and come off again") {
            MarkdownFormat.BulletList.turns(lines("«one", "", "  two»")) shouldBe lines(FIRST, "", "  - two»")
            MarkdownFormat.NumberedList.turns(lines(FIRST, DONE)) shouldBe lines("«1. one", "2. two»")
            MarkdownFormat.TaskList.turns(lines("«1. one", "2) two»")) shouldBe lines("«- [ ] one", "- [ ] two»")
            MarkdownFormat.TaskList.turns(lines("«- [x] one", "- [ ] two»")) shouldBe lines("«one", LAST)
            MarkdownFormat.BulletList.turns("|") shouldBe "- |"
        }

        test("leave the lines around the selection alone") {
            MarkdownFormat.BulletList.turns(lines("a", "b|", "c")) shouldBe lines("a", "- b|", "c")
            MarkdownFormat.BulletList.turns(lines("«a", "»b")) shouldBe lines("«- a»", "b")
        }

        test("of a quote stand before whatever the line is") {
            MarkdownFormat.Quote.turns(lines(FIRST, "", LAST)) shouldBe lines("«> - one", ">", "> two»")
            MarkdownFormat.Quote.turns(lines("«> - one", ">", ">two»")) shouldBe lines(FIRST, "", LAST)
        }

        test("of a block of code stand above and below, longer than those inside") {
            MarkdownFormat.CodeBlock.turns("va|l a") shouldBe lines("```", "va|l a", "```")
            MarkdownFormat.CodeBlock.turns(lines("«a", "```", "b»")) shouldBe lines("````", "«a", "```", "b»", "````")
            MarkdownFormat.CodeBlock.turns(lines("«```kotlin", "a", "```»")) shouldBe "«a»"
        }
    }
})
