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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.components.prose

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val THIRD: Int = 3

class ProseTextScopeImplTest : FunSpec({
    val style = ProseStyles.Default.resolve(Theme.light())

    test("joins the pieces of a text and styles strong, stressed and code parts") {
        val scope = ProseTextScopeImpl(style)
        scope.text("Run ")
        scope.code("check")
        scope.strong(" now")
        scope.emphasis("!")
        val text = scope.build()

        text.text shouldBe "Run check now!"
        val spans = text.spanStyles
        spans.joinToString(separator = " ") { [_, start, end] -> "$start-$end" } shouldBe "4-9 9-13 13-14"
        spans.first().item.fontFamily shouldBe style.codeFamily
        spans.first().item.background shouldBe style.codeBackground
        spans[1].item.fontWeight shouldBe style.strongWeight
        spans.last().item.fontStyle shouldBe FontStyle.Italic
        scope.links shouldBe emptyList()
    }

    test("remembers where a link lies and underlines it in the link color") {
        val clicks = mutableListOf<String>()
        val scope = ProseTextScopeImpl(style)
        scope.text("Read ")
        scope.link(text = "the guide") { clicks += "guide" }
        val link = scope.links.single()
        val span = scope.build().spanStyles.single()

        "${link.start}-${link.end} ${link.label}" shouldBe "5-14 the guide"
        span.item.color shouldBe style.linkColor
        span.item.textDecoration shouldBe TextDecoration.Underline
        link.onClick()
        clicks shouldBe listOf("guide")
    }

    test("collects the items of a list in their order") {
        val list = ProseListScopeImpl()
        list.item("One")
        list.item { strong("Two") }
        val texts = list.items.map { item ->
            val scope = ProseTextScopeImpl(style).apply(item)
            scope.build().text
        }

        texts shouldBe listOf("One", "Two")
    }

    test("numbers an item in the language of the theme") {
        ProseNumber(formatsOf("en")).of(index = THIRD) shouldBe "3."
        ProseNumber(formatsOf("en")) shouldBe ProseNumber(formatsOf("en"))
        ProseNumber(formatsOf("en")).hashCode() shouldBe ProseNumber(formatsOf("en")).hashCode()
        style.number(1) shouldBe "1."
    }
})
