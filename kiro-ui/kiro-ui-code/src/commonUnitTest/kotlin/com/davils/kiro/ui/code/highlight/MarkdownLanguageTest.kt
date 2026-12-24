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

package com.davils.kiro.ui.code.highlight

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private val markdown: CodeLanguage = languageOf("md")

class MarkdownLanguageTest : FunSpec({
    test("headings, rules and quotes are marked, and what only looks like them is not") {
        markdown.marked("## Title", "---", "> said") shouldContainExactly
            listOf("Heading:## Title", "Comment:---", "Comment:>")
        markdown.marked("#Title", "####### seven", "--", "").shouldBeEmpty()
    }

    test("points of a list and their boxes are marked") {
        markdown.marked("- one", "12. two", "  * [x] done") shouldContainExactly
            listOf("Keyword:-", "Keyword:12.", "Keyword:*", "Annotation:[x]")
        markdown.marked("-one", "12 two").shouldBeEmpty()
    }

    test("emphasis, code, links, tags and cells are marked in a line") {
        markdown.marked("a **b** `c|d` ![e](f) <br> | g") shouldContainExactly
            listOf("Type:**b**", "Text:`c|d`", "Function:![e]", "Text:(f)", "Tag:<br>", "Comment:|")
    }

    test("marks without an end, in a word or behind a backslash are text") {
        markdown.marked("a ** b", "snake_case_name", """\*a\*""", "[a] (b", "`open", "*open").shouldBeEmpty()
    }

    test("a block of code goes over its lines until a fence as long as the first") {
        markdown.marked("````kotlin", "# a", "```", "````", "*b*") shouldContainExactly
            listOf("Annotation:````kotlin", "Text:# a", "Text:```", "Annotation:````", "Type:*b*")
        markdown.marked("```a`b", "~~~") shouldContainExactly listOf("Annotation:~~~")
    }
})
