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

package com.davils.kiro.translation.core.tag

import com.davils.kiro.translation.core.Limits
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain

private val CANONICAL: Map<String, String> = mapOf(
    "DE" to "de",
    "de_at" to "de-AT",
    "ZH-hant-tw" to "zh-Hant-TW",
    "es-419" to "es-419",
    "zh-yue-HK" to "yue-HK",
    "sl-Rozaj-biske-1994" to "sl-rozaj-biske-1994",
    "de-1901" to "de-1901",
    "ar-u-nu-arab-t-en" to "ar-t-en-u-nu-arab",
    "de-x-Intern" to "de-x-intern",
    "x-whatever" to "und-x-whatever",
    "i-klingon" to "tlh",
    "en-GB-oed" to "en-GB-oxendict",
    "art-lojban" to "jbo",
)

private val MALFORMED: List<String> = listOf(
    "",
    "d",
    "de-",
    "-de",
    "de--AT",
    "de AT",
    "de-AT-DE",
    "de-1901-1901",
    "de-u",
    "de-u-nu-u-hc",
    "de-x",
    "dé",
    "abcdefghi",
    "germ-yue",
)

private fun extensionOf(tag: String): TagExtension = LanguageTag.of(tag).run { extensions.single() }

class LanguageTagTest : FunSpec({
    test("a tag is read in any form and written in its canonical one") {
        CANONICAL.forEach { (text, canonical) -> "${LanguageTag.of(text)}" shouldBe canonical }
    }

    test("a tag tells its parts") {
        val tag = LanguageTag.of("zh-Hant-TW-u-nu-hant-hc-h23-x-a-b")
        tag.language shouldBe "zh"
        tag.script shouldBe "Hant"
        tag.region shouldBe "TW"
        tag.extensions.map { extension -> "$extension" } shouldBe listOf("u-nu-hant-hc-h23")
        tag.privateUse shouldBe listOf("a", "b")
        tag.unicodeValue("nu") shouldBe "hant"
        tag.unicodeValue("ca") shouldBe null
        LanguageTag.of("de-u-kn-co-phonebk").unicodeValue("kn") shouldBe ""
        "${tag.withoutExtensions()}" shouldBe "zh-Hant-TW"
    }

    test("what is no tag is refused, however long it is, and shown escaped") {
        MALFORMED.forEach { text -> LanguageTag.ofOrNull(text) shouldBe null }
        LanguageTag.ofOrNull("de" + "-abcde".repeat(Limits.MAX_TAG_LENGTH)) shouldBe null
        val refusal = shouldThrow<IllegalArgumentException> { LanguageTag.of("de\u202EAT") }
        refusal.message.orEmpty() shouldNotContain "\u202E"
    }

    test("two tags are equal when their canonical texts are") {
        LanguageTag.of("iw-il") shouldBe LanguageTag.of("IW-IL")
        LanguageTag.of("de").hashCode() shouldBe LanguageTag.of("DE").hashCode()
        LanguageTag.of("de") shouldNotBe LanguageTag.of("de-DE")
        val (first, second, third) = listOf("de-u-nu-latn", "en-u-nu-latn", "en-u-nu-arab").map(::extensionOf)
        first shouldBe second
        first.hashCode() shouldBe second.hashCode()
        first shouldNotBe third
    }
})
