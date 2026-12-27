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

package com.davils.kiro.translation.core.locale

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.fixture.Offered
import com.davils.kiro.translation.core.tag.LanguageTag
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val GERMANY: String = "de-DE"

private const val ARGENTINA: String = "es-AR"

private const val LATIN_AMERICA: String = "es-419"

private const val SIMPLIFIED: String = "zh-Hans"

private const val TRADITIONAL: String = "zh-Hant"

private fun Languages.choose(vararg wanted: String, isDraftAllowed: Boolean = false): String? {
    val tags = wanted.map(LanguageTag::of)
    return negotiate(wanted = tags, isDraftAllowed = isDraftAllowed)?.toString()
}

class NegotiationTest : FunSpec({
    test("the first wish with a match wins, however close the match for a later one is") {
        val languages = Offered.languagesOf("en", "de", "es")
        languages.choose("fr", "de-CH", "en") shouldBe "de"
        languages.choose("fr") shouldBe null
        languages.choose() shouldBe null
    }

    test("a region finds itself, then a wider region, then the language") {
        val languages = Offered.languagesOf("en", "es", LATIN_AMERICA, ARGENTINA, "de-AT", GERMANY)
        languages.choose(ARGENTINA) shouldBe ARGENTINA
        languages.choose("es-MX") shouldBe LATIN_AMERICA
        languages.choose("es-ES") shouldBe "es"
        languages.choose("de-CH") shouldBe GERMANY
        languages.choose("de") shouldBe GERMANY
    }

    test("a script is never taken for another one") {
        val languages = Offered.languagesOf("en", SIMPLIFIED, TRADITIONAL, "sr-Latn")
        languages.choose("zh") shouldBe SIMPLIFIED
        languages.choose("zh-TW") shouldBe TRADITIONAL
        languages.choose("zh-HK") shouldBe TRADITIONAL
        languages.choose("sr") shouldBe null
        languages.choose("sr-Latn-RS") shouldBe "sr-Latn"
    }

    test("a language that is understood is offered in the script of the wish") {
        val both = Offered.languagesOf("en", SIMPLIFIED, TRADITIONAL)
        listOf("yue", "yue-Hant-HK", "yue-HK", "nan-TW").forEach { wish -> both.choose(wish) shouldBe TRADITIONAL }
        listOf("yue-Hans-CN", "yue-CN").forEach { wish -> both.choose(wish) shouldBe SIMPLIFIED }
        Offered.languagesOf("en", TRADITIONAL).choose("yue-Hant-HK") shouldBe TRADITIONAL
        Offered.languagesOf("en", TRADITIONAL).choose("yue-CN") shouldBe null
        Offered.languagesOf("en", "az", "az-Arab").choose("azb") shouldBe "az-Arab"
        Offered.languagesOf("en", TRADITIONAL, "zh-Hant-HK").choose("yue-HK") shouldBe "zh-Hant-HK"
    }

    test("a variant is chosen only when it is wanted") {
        val languages = Offered.languagesOf("en", "de-1901", "de")
        languages.choose("de") shouldBe "de"
        languages.choose("de-CH-1901") shouldBe "de-1901"
        languages.choose("de-1996") shouldBe "de"
    }

    test("an old tag and a language that is understood find their way, extensions aside") {
        val languages = Offered.languagesOf("en", "de", "he")
        languages.choose("iw-IL") shouldBe "he"
        languages.choose("gsw-CH") shouldBe "de"
        languages.choose("de-DE-u-co-phonebk") shouldBe "de"
        languages.find(LanguageTag.of("de-u-co-phonebk"))?.toString() shouldBe "de"
        languages.find(LanguageTag.of("fr")) shouldBe null
    }

    test("a draft is offered only where drafts are allowed") {
        val languages = Offered.languagesOf("en", "de", drafts = setOf("de"))
        languages.choose("de") shouldBe null
        languages.choose("de", isDraftAllowed = true) shouldBe "de"
    }

    test("a long list of wishes is cut off") {
        val languages = Offered.languagesOf("en", "de")
        val wanted = Array(Limits.MAX_WANTED_LANGUAGES) { "fr" }.toList() + "de"
        languages.negotiate(wanted.map(LanguageTag::of)) shouldBe null
        "$languages" shouldBe "Languages(source=en, all=[en, de])"
    }
})
