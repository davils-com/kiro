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

package com.davils.kiro.translation.core.message

import com.davils.kiro.translation.core.fixture.Offered
import com.davils.kiro.translation.core.format.Formats
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ID: String = "shop.greeting"

private const val REPORT: String = "report.pdf"

private const val HELLO: String = "Hello"

private const val TRADITIONAL: String = "你好"

private const val SIMPLIFIED: String = "你们好"

private const val HALLO: String = "Hallo"

private val catalogs: TextCatalogs<String> = TextCatalogs(
    source = TextCatalog(tag = "en", isDraft = false) { HELLO },
    translations = listOf(
        TextCatalog(tag = "de", isDraft = false) { HALLO },
        TextCatalog(tag = "fr", isDraft = true) { "Bonjour" },
        TextCatalog(tag = "zh-Hant", isDraft = false) { TRADITIONAL },
    ),
)

private fun greeting(name: String): Message =
    Message.translated(id = ID, arguments = listOf(name)) { formats -> "${catalogs.of(formats)} $name" }

class MessageTest : FunSpec({
    test("a message becomes a text in the language it is shown in") {
        greeting("Ada").text(Offered.German) shouldBe "Hallo Ada"
        greeting("Ada").text(Formats(Offered.English)) shouldBe "Hello Ada"
        Message.of(REPORT).text(Offered.Arabic) shouldBe REPORT
        Message.of(REPORT).literal shouldBe REPORT
        greeting("Ada").literal shouldBe null
    }

    test("a language without texts takes those of its fallback, at last those of the source") {
        catalogs.of(Formats(Offered.Bavarian)) shouldBe HALLO
        catalogs.of(Formats(Offered.languageOf("de-AT"))) shouldBe HALLO
        catalogs.of(Formats(Offered.languageOf("zh-Hant-TW"))) shouldBe TRADITIONAL
        catalogs.of(Formats(Offered.languageOf("zh"))) shouldBe HELLO
        catalogs.of(Formats(Offered.Arabic)) shouldBe HELLO
    }

    test("a language written in another script than usual never takes the texts of the usual one") {
        val taiwan = Formats(Offered.languageOf(tag = "zh-TW", text = "script=Hant"))
        catalogs.of(taiwan) shouldBe TRADITIONAL
        val simplified = TextCatalogs(
            source = TextCatalog(tag = "en", isDraft = false) { HELLO },
            translations = listOf(TextCatalog(tag = "zh", isDraft = false) { SIMPLIFIED }),
        )
        simplified.of(taiwan) shouldBe HELLO
        simplified.of(Formats(Offered.languageOf("zh-SG"))) shouldBe SIMPLIFIED
    }

    test("a draft is shown only where drafts are allowed") {
        val french = Offered.languageOf("fr")
        catalogs.of(Formats(french)) shouldBe HELLO
        catalogs.of(Formats(language = french, isDraftAllowed = true)) shouldBe "Bonjour"
    }

    test("messages are equal by id and values and show no value") {
        greeting("Ada") shouldBe greeting("Ada")
        greeting("Ada").hashCode() shouldBe greeting("Ada").hashCode()
        greeting("Ada") shouldNotBe greeting("Bob")
        "${greeting("Ada")}" shouldBe "Message(id=shop.greeting, arguments=1)"
        "$catalogs" shouldBe
            "TextCatalogs(source=TextCatalog(tag=en, isDraft=false), languages=[de, fr, zh-Hant, en])"
    }
})
