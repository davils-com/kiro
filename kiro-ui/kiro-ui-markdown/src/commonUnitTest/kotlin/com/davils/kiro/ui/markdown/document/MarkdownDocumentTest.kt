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

package com.davils.kiro.ui.markdown.document

import com.davils.kiro.ui.markdown.fixture.documentOf
import com.davils.kiro.ui.markdown.fixture.lines
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private fun tasks(first: String, second: String): String = lines("Intro [ ]", "", first, second, "- c")

private fun tasksOf(text: String): List<ListItem> {
    val lists = documentOf(text).blocks.filterIsInstance<MarkdownBlock.Listing>()
    return lists.flatMap { list -> list.items }
}

class MarkdownDocumentTest : FunSpec({
    context("the outline") {
        test("names each heading after its text, and tells equal ones apart") {
            val text = lines("# Über *uns*", "## A, b!", "## A b", "## A b 1", "## ???", "> # Inside")
            val ids = documentOf(text).outline.map { entry -> entry.id }

            ids shouldContainExactly listOf("über-uns", "a-b", "a-b-1", "a-b-1-1", "section")
        }

        test("is empty without headings") {
            MarkdownDocument.Empty.outline.shouldBeEmpty()
        }
    }

    context("plain text") {
        test("is the text without its styles") {
            val text = "**a** _b_ ~~c~~ `d` [e](/f) ![g](/h) <i>\ni  \nj"
            val paragraph = documentOf(text).blocks.single() as MarkdownBlock.Paragraph

            paragraph.content.plainText() shouldBe "a b c d e g <i> i j"
        }
    }

    context("tasks") {
        test("change in the text and nothing else does") {
            val text = tasks(first = "- [ ] a [ ]", second = "- [X] b")
            val [open, done, none] = tasksOf(text)

            text.withTask(item = open, isChecked = true) shouldBe tasks(first = "- [x] a [ ]", second = "- [X] b")
            text.withTask(item = done, isChecked = false) shouldBe tasks(first = "- [ ] a [ ]", second = "- [ ] b")
            text.withTask(item = none, isChecked = true) shouldBe text
        }

        test("of another text change nothing") {
            val [task] = tasksOf("Something before it\n\n- [ ] a")

            "short".withTask(item = task, isChecked = true) shouldBe "short"
            "Something before it, but no task".withTask(item = task, isChecked = true) shouldBe
                "Something before it, but no task"
        }
    }

    test("a heading has one of six levels") {
        val range = SourceRange(start = 0, end = 1)

        shouldThrow<IllegalArgumentException> {
            MarkdownBlock.Heading(level = 7, content = emptyList(), range = range)
        }
    }
})
