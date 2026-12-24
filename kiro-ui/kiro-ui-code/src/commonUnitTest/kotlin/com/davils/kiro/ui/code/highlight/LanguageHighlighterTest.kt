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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

private const val LONG: Int = 10_001

private val java: CodeLanguage = languageOf("java")

private val red: HighlightStyle = HighlightStyle(mapOf(TokenKind.Comment to SpanStyle(color = Color.Red)))

class LanguageHighlighterTest : FunSpec({
    context("highlighter") {
        val highlighter = LanguageHighlighter(language = java, style = red)

        test("carries a comment over its lines, but not when it is asked for a single one") {
            val last = "b */ c"
            val lines = highlighter.highlightAll(listOf("/* a", last))
            val alone = highlighter.highlight(last)
            val ends = lines.flatMap { line -> line.spanStyles.map { span -> span.end } }

            lines.map { line -> line.text } shouldBe listOf("/* a", last)
            ends.map { end -> end == "b */".length } shouldBe listOf(true, true)
            alone.spanStyles.shouldBeEmpty()
        }

        test("leaves a very long line plain and what is open before it open") {
            val lines = highlighter.highlightAll(listOf("/*", "x".repeat(LONG), "a"))

            lines.map { line -> line.spanStyles.size } shouldBe listOf(1, 0, 1)
        }

        test("keeps the parts of a careless language inside the line") {
            val careless = LanguageHighlighter(language = ReachingLanguage, style = red)
            val [line, short] = careless.highlightAll(listOf("abc", "a"))

            line.spanStyles.single().end shouldBe line.length
            short.spanStyles.shouldBeEmpty()
        }

        test("equals one of the same language and style") {
            val same = LanguageHighlighter(language = java, style = red.copy())

            same shouldBe highlighter
            same.hashCode() shouldBe highlighter.hashCode()
            LanguageHighlighter(language = languageOf("c"), style = red) shouldNotBe highlighter
            same.toString() shouldContain "java"
        }
    }

    context("style") {
        test("takes its colors from the roles of the theme") {
            val theme = Theme.dark()
            val spans = HighlightStyles.Default.resolve(theme).spans

            spans[TokenKind.Keyword]?.color shouldBe theme.colors.accent.content
            spans[TokenKind.Comment]?.color shouldBe theme.colors.content.subtle
            spans[TokenKind.Function] shouldBe null
        }
    }

    context("token") {
        test("needs a start before its end") {
            shouldThrow<IllegalArgumentException> { CodeToken(kind = TokenKind.Text, start = 2, end = 1) }
            shouldThrow<IllegalArgumentException> { CodeToken(kind = TokenKind.Text, start = -1, end = 1) }
        }
    }
})
