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
import com.davils.kiro.translation.compiler.emit.BundleNames
import com.davils.kiro.translation.compiler.fixture.Workspace
import com.davils.kiro.translation.compiler.fixture.codes
import com.davils.kiro.translation.compiler.fixture.file
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val TITLE: String = "title: Cart"

private const val SOURCE: String = "en.yaml"

private const val UNKNOWN: String = "language.unknown"

private const val DEPRECATED: String = "language.deprecated"

private const val FALLBACK: String = "language.fallback"

private const val ENGLISH: String = "LanguageEn"

private const val ENGLISH_TAG: String = "en"

private const val TAIWAN: String = "zh-TW"

private const val AUSTRIAN: String = "de-AT"

private const val DANISH: String = "da"

private const val BOKMAL: String = "nb"

private const val SIMPLIFIED: String = "zh"

private const val TRADITIONAL: String = "zh-Hant"

private const val LANGUAGES: String = "ShopLanguages"

private const val TAIWANESE_FILE: String = "LanguageZhTw"

private const val FROM_ENGLISH: String = "fallback = LanguageEn.language"

private val UNDERSTOOD: List<List<String>> = listOf(
    listOf(DANISH, BOKMAL),
    listOf(BOKMAL, DANISH),
    listOf(BOKMAL, "no"),
    listOf(DANISH, BOKMAL, "no"),
    listOf("hr", "bs", "sr"),
)

private val SCRIPTS: Map<String, String> = mapOf(
    TAIWAN to "ZhHant",
    "zh-HK" to "ZhHantHk",
    "sr-ME" to "SrLatnMe",
    "pa-PK" to "PaArab",
    "uz-AF" to "UzArab",
    "zh-SG" to "Zh",
    AUSTRIAN to "DeAt",
)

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

private suspend fun written(source: String, others: List<String>): Compilation {
    val workspace = Workspace.create()
    (others + source).forEach { tag -> workspace.write(file = "$tag.yaml", text = TITLE) }
    return workspace.compile(languages = others.map { tag -> LanguageRequest(tag) }, source = source)
}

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
        val compiled = offering(LanguageRequest("de"), dialect(AUSTRIAN), dialect("gsw"))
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

    test("languages whose speakers understand each other are offered together") {
        UNDERSTOOD.forEach { tags -> written(source = ENGLISH_TAG, others = tags).codes() shouldBe emptyList() }
        written(source = DANISH, others = listOf(BOKMAL)).codes() shouldBe emptyList()
        written(source = "hr", others = listOf("bs", "sr")).codes() shouldBe emptyList()
        written(source = BOKMAL, others = listOf(DANISH, "no")).codes() shouldBe emptyList()
        written(source = "gsw", others = listOf("de")).codes() shouldBe emptyList()
    }

    test("the source is a regional language next to the wider one, which falls back to it") {
        val compiled = written(source = AUSTRIAN, others = listOf("de"))
        compiled.codes() shouldBe emptyList()
        compiled.file("LanguageDe") shouldContain "fallback = LanguageDeAt.language"
        compiled.file("LanguageDeAt") shouldContain "fallback = null"
        written(source = "en-GB", others = listOf(ENGLISH_TAG)).codes() shouldBe emptyList()
        written(source = "pt-BR", others = listOf("pt")).codes() shouldBe emptyList()
    }

    test("a language that names the one that understands it is no circle") {
        val chosen = offering(LanguageRequest(DANISH), LanguageRequest(tag = BOKMAL, fallback = DANISH))
        chosen.codes() shouldBe emptyList()
        chosen.file("LanguageNb") shouldContain "fallback = LanguageDa.language"
        chosen.file("LanguageDa") shouldContain FROM_ENGLISH
        offering(LanguageRequest(tag = DANISH, fallback = BOKMAL), LanguageRequest(tag = BOKMAL, fallback = DANISH))
            .codes() shouldContain FALLBACK
    }

    test("a regional language has the formats of its script and never the texts of another one") {
        SCRIPTS.forEach { (tag, locale) ->
            val file = "Language${BundleNames.suffixOf(tag)}"
            offering(LanguageRequest(tag)).file(file) shouldContain "LocaleData(Locale$locale.data"
        }
        val taiwan = offering(LanguageRequest(SIMPLIFIED), LanguageRequest(tag = TAIWAN, isDraft = true))
        taiwan.file(TAIWANESE_FILE) shouldContain FROM_ENGLISH
        taiwan.file(TAIWANESE_FILE) shouldContain "script=Hant"
        val both = offering(LanguageRequest(SIMPLIFIED), LanguageRequest(TRADITIONAL), LanguageRequest(TAIWAN))
        both.file(TAIWANESE_FILE) shouldContain "fallback = LanguageZhHant.language"
        offering(LanguageRequest(SIMPLIFIED), LanguageRequest("zh-SG")).file("LanguageZhSg") shouldContain
            "fallback = LanguageZh.language"
    }

    test("the likely scripts of a language that understands an offered one are known") {
        val chinese = offering(LanguageRequest("zh-Hans"), LanguageRequest(TRADITIONAL)).file(LANGUAGES)
        listOf("yue=Hant-HK", "yue-CN=Hans-CN", "nan-TW=Hant-TW").forEach { likely -> chinese shouldContain likely }
        offering(LanguageRequest("de")).file(LANGUAGES) shouldNotContain "gsw=Latn"
    }

    test("the languages know the regions, the names and the closest languages of CLDR") {
        val compiled = offering(LanguageRequest("de"), LanguageRequest(TRADITIONAL))
        compiled.file(ENGLISH) shouldContain "\"DE\" to regionDE"
        compiled.file(ENGLISH) shouldContain "name.de=German"
        compiled.file("LanguageDe") shouldContain "name.zh-Hant=Chinesisch (traditionell)"
        compiled.file("LanguageZhHant") shouldContain "regionHK"
        compiled.file(LANGUAGES) shouldContain "zh-TW=Hant-TW"
    }

    test("a library has texts but no languages of its own") {
        val workspace = Workspace.create().write(file = SOURCE, text = TITLE)
        val compiled = workspace.compile(languagesName = "")
        compiled.files.none { file -> "Language" in file.path || "Locale" in file.path } shouldBe true
    }
})
