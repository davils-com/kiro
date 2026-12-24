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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val PIECES: String = """' /* */ < > <!-- --> = \\ @ # % [ a1 - ` ü : { " ." """
private const val LINES: Int = 200
private const val COLUMNS: Int = 12
private const val STEP: Int = 7

private fun mixedLines(): List<String> {
    val pieces = PIECES.split(' ') + " "
    return List(LINES) { row ->
        val line = List(COLUMNS) { column -> pieces[(row * STEP + column * (row + 1)) % pieces.size] }
        line.joinToString(separator = "")
    }
}

class CodeLanguageTest : FunSpec({
    context("curly languages") {
        test("Kotlin knows keywords, types, texts, numbers, annotations, calls and comments") {
            val line = """@A.b internal fun Demo(size: Int = 1_2.5f) { text("a // \" b") } // done"""

            languageOf("kt").marked(line) shouldContainExactly listOf(
                "Annotation:@A.b",
                "Keyword:internal",
                "Keyword:fun",
                "Type:Demo",
                "Type:Int",
                "Number:1_2.5f",
                "Function:text",
                """Text:"a // \" b"""",
                "Comment:// done",
            )
        }

        test("a nested comment ends with its last mark") {
            languageOf("kotlin").marked("/* a /* b */", "val */ val") shouldContainExactly
                listOf("Comment:/* a /* b */", "Comment:val */", "Keyword:val")
        }

        test("a comment that is not nested ends with its first mark") {
            languageOf("java").marked("/* a /* b */ int") shouldContainExactly
                listOf("Comment:/* a /* b */", "Type:int")
        }

        test("an open text ends with its line") {
            languageOf("java").marked("'open", "int 'x\\") shouldContainExactly
                listOf("Text:'open", "Type:int", "Text:'x\\")
        }

        test("a directive of C starts a line only") {
            languageOf("c++").marked("  #include <a>", "a # b") shouldContainExactly
                listOf("Annotation:#include <a>")
        }

        test("Rust keeps a lifetime apart from a character") {
            languageOf("rs").marked("""&'a str '"' x""") shouldContainExactly listOf("Type:str", """Text:'"'""")
        }
    }

    context("languages of data") {
        test("JSON tells keys from texts") {
            languageOf("json").marked("""{ "a" : "b", "c": [true, -1.5e3] }""") shouldContainExactly listOf(
                """Property:"a"""",
                """Text:"b"""",
                """Property:"c"""",
                "Keyword:true",
                "Number:1.5e3",
            )
        }

        test("YAML keeps the mark of a comment inside a word and the scheme of an address") {
            languageOf("yml").marked("- name: http://a#b # c", "on: 'x'") shouldContainExactly
                listOf("Property:name", "Comment:# c", "Property:on", "Text:'x'")
        }

        test("TOML names its sections") {
            languageOf("toml").marked("[[a.b]]", "key = 'c\\'") shouldContainExactly
                listOf("Heading:[[a.b]]", "Property:key", "Text:'c\\'")
        }

        test("SQL reads its words in any case") {
            languageOf("sql").marked("Select 'it''s' FROM t -- x") shouldContainExactly
                listOf("Keyword:Select", "Text:'it'", "Text:'s'", "Keyword:FROM", "Comment:-- x")
        }
    }

    context("scripts") {
        test("a shell knows variables, assignments and comments") {
            languageOf("bash").marked($$"A=1 && [ b == $A ] # c#d", "echo x#y") shouldContainExactly
                listOf("Property:A", "Number:1", $$"Annotation:$A", "Comment:# c#d")
        }

        test("Python knows a text over several lines") {
            languageOf("py").marked("'''a", "b'''", "@a.b def f(): pass") shouldContainExactly listOf(
                "Text:'''a",
                "Text:b'''",
                "Annotation:@a.b",
                "Keyword:def",
                "Function:f",
                "Keyword:pass",
            )
        }
    }

    context("markup") {
        test("tags, attributes and values are apart, also over several lines") {
            languageOf("xml").marked("a <b c='d", "e' f=\"g\"/> <!-- h", "i --> </b> < 1") shouldContainExactly listOf(
                "Tag:<b",
                "Property:c",
                "Text:'d",
                "Text:e'",
                "Property:f",
                "Text:\"g\"",
                "Tag:>",
                "Comment:<!-- h",
                "Comment:i -->",
                "Tag:</b",
                "Tag:>",
            )
        }

        test("HTML highlights its scripts and styles in their own language") {
            val end = "b */ let x</script><style>a { b: 1px }</style>"

            languageOf("html").marked("<script>", "/* a", end) shouldContainAll
                listOf("Comment:/* a", "Comment:b */", "Keyword:let", "Property:b", "Tag:</style")
        }

        test("a state that is not of the language is taken as nothing open") {
            languageOf("html").tokenize(line = "<a>", state = LineState("other||")).tokens.size shouldBe 2
            listOf("99:1", "0:0", "x").forEach { state ->
                languageOf("java").tokenize(line = "int", state = LineState(state)).tokens.size shouldBe 1
            }
        }
    }

    context("diffs") {
        test("tells added from removed lines") {
            languageOf("patch").marked("--- a", "+++ b", "@@ -1 @@", "+x", "-y", " z") shouldContainExactly
                listOf("Heading:--- a", "Heading:+++ b", "Annotation:@@ -1 @@", "Added:+x", "Removed:-y")
        }
    }

    context("a language of your own") {
        test("needs a name in lower case and marks that are not empty") {
            shouldThrow<IllegalArgumentException> { codeLanguage("Upper") {} }
            shouldThrow<IllegalArgumentException> { codeLanguage("") {} }
            shouldThrow<IllegalArgumentException> { codeLanguage("a") { lineComment("") } }
            shouldThrow<IllegalArgumentException> { codeLanguage("a") { text("") } }
        }

        test("takes over the names of the language before it") {
            val first = codeLanguage("first") { aliases("x") }
            val second = codeLanguage("second") { aliases("x") }
            val languages = CodeLanguages(listOf(first)) + second

            languages["X "] shouldBe second
            languages["first"] shouldBe first
            languages["y"] shouldBe null
        }

        test("says its name") {
            languageOf("go").toString() shouldContain "go"
            languageOf("xml").toString() shouldContain "xml"
        }
    }

    context("any input") {
        test("no language throws, and its tokens are in order and inside the line") {
            CodeLanguages.Default.all.forEach { language ->
                mixedLines().fold(initial = LineState.Start) { state, line ->
                    val tokenized = language.tokenize(line = line, state = state)
                    val edges = tokenized.tokens.flatMap { token -> listOf(token.start, token.end) }
                    val last = edges.lastOrNull() ?: 0
                    edges shouldBe edges.sorted()
                    last shouldBeLessThanOrEqual line.length
                    tokenized.state
                }
            }
        }

        test("an empty line and a plain word have no tokens") {
            val marked = languageOf("go").marked("", "word")

            marked.shouldBeEmpty()
        }
    }
})
