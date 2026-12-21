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

package com.davils.kiro.gallery.page

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private fun AnnotatedString.colorOf(part: String): Color? {
    val start = text.indexOf(part)
    val span = spanStyles.firstOrNull { range -> range.start == start && range.end == start + part.length }
    return span?.run { item.color }
}

class KotlinHighlighterTest : FunSpec({
    val palette = codePaletteOf(Theme.light())
    val highlighter = KotlinHighlighter(palette)

    context("highlighter") {
        test("keeps the text of a line") {
            val line = "    val name = \"Kiro\" // the name"

            highlighter.highlight(line).text shouldBe line
            highlighter.highlight("").spanStyles.shouldBeEmpty()
        }

        test("colors keywords, types, texts, numbers, annotations and comments") {
            val line = "@Composable internal fun Demo(size: Int = 12) { Text(\"a // b\") } // done"
            val colored = highlighter.highlight(line)

            colored.colorOf("@Composable") shouldBe palette.annotation
            colored.colorOf("internal") shouldBe palette.keyword
            colored.colorOf("fun") shouldBe palette.keyword
            colored.colorOf("Demo") shouldBe palette.type
            colored.colorOf("12") shouldBe palette.number
            colored.colorOf("\"a // b\"") shouldBe palette.text
            colored.colorOf("// done") shouldBe palette.comment
            colored.colorOf("size") shouldBe null
        }

        test("takes its colors from the roles of the theme") {
            val dark = Theme.dark()

            codePaletteOf(dark).keyword shouldBe dark.colors.accent.content
            codePaletteOf(dark).comment shouldBe dark.colors.content.subtle
            palette.literals shouldBe listOf(palette.comment, palette.text, palette.annotation, palette.number)
        }
    }
})
