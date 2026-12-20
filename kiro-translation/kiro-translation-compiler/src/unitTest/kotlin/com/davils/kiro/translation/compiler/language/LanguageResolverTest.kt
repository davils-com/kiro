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

package com.davils.kiro.translation.compiler.language

import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.LanguageRequest
import com.davils.kiro.translation.compiler.fixture.Workspace
import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val TITLE: String = "title: Cart"

private const val SOURCE: String = "en.yaml"

private const val UNKNOWN: String = "language.unknown"

private const val DEPRECATED: String = "language.deprecated"

private const val FALLBACK: String = "language.fallback"

private const val ENGLISH: String = "LanguageEn"

private val REFUSED: Map<String, String> = mapOf(
    "d" to "language.invalid",
    "xxq" to UNKNOWN,
    "de-ZQ" to UNKNOWN,
    "de-Qqqq" to UNKNOWN,
    "de-nowhere" to UNKNOWN,
    "iw" to DEPRECATED,
    "de_AT" to DEPRECATED,
    "my-BU" to DEPRECATED,
)

private fun dialect(tag: String, fallback: String? = null): LanguageRequest =
    LanguageRequest(tag = tag, fallback = fallback, isDialect = true)

private suspend fun offering(vararg languages: LanguageRequest): Compilation {
    val workspace = Workspace.create().write(file = SOURCE, text = TITLE)
    languages.forEach { language -> workspace.write(file = "${language.tag}.yaml", text = TITLE) }
    return workspace.compile(languages.toList())
}

class LanguageResolverTest : FunSpec({
    test("a tag that is malformed, not registered or replaced is refused") {
        REFUSED.forEach { (tag, code) -> offering(LanguageRequest(tag)).codes() shouldContain code }
    }

    test("a language for private use is accepted") {
        offering(LanguageRequest("qaa")).codes() shouldBe emptyList()
    }

    test("a dialect falls back to the wider language of its tag, or to one its speakers understand") {
        val compiled = offering(LanguageRequest("de"), dialect("de-AT"), dialect("gsw"))
        compiled.codes() shouldBe emptyList()
        compiled.file("ShopCatalogDeAt") shouldContain "class ShopCatalogDeAt : ShopCatalogDe()"
        compiled.file("ShopCatalogGsw") shouldContain "class ShopCatalogGsw : ShopCatalogDe()"
    }

    test("a dialect nothing is known about names its fallback") {
        offering(LanguageRequest("de"), dialect("bar")).codes() shouldBe listOf(
            FALLBACK,
        )
        val compiled = offering(LanguageRequest("de"), dialect("bar", fallback = "de"))
        compiled.codes() shouldBe emptyList()
        compiled.file("LanguageBar") shouldContain "LocaleDe.data"
    }

    test("a fallback is declared, and languages never fall back to each other in a circle") {
        val lost = offering(LanguageRequest(tag = "de", fallback = "fr"))
        lost.codes() shouldContain FALLBACK
        val circle = offering(dialect("bar", fallback = "gsw"), dialect("gsw", fallback = "bar"))
        circle.codes() shouldContain FALLBACK
        offering(LanguageRequest("de"), LanguageRequest("de")).codes() shouldContain FALLBACK
    }

    test("the languages know the regions, the names and the closest languages of CLDR") {
        val compiled = offering(LanguageRequest("de"), LanguageRequest("zh-Hant"))
        compiled.file(ENGLISH) shouldContain "\"DE\" to regionDE"
        compiled.file(ENGLISH) shouldContain "name.de=German"
        compiled.file("LanguageDe") shouldContain "name.zh-Hant=Chinesisch (traditionell)"
        compiled.file("LanguageZhHant") shouldContain "regionHK"
        compiled.file("ShopLanguages") shouldContain "zh-TW=Hant-TW"
    }

    test("a library has texts but no languages of its own") {
        val workspace = Workspace.create().write(file = SOURCE, text = TITLE)
        val compiled = workspace.compile(languagesName = "")
        compiled.files.none { file -> "Language" in file.path || "Locale" in file.path } shouldBe true
    }
})
