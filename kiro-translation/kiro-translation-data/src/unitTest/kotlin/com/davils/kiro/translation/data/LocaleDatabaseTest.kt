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

package com.davils.kiro.translation.data

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val AUSTRIAN: String = "de-AT"

private val database: LocaleDatabase = LocaleDatabase()

class LocaleDatabaseTest : FunSpec({
    test("every locale leads to the root") {
        val lost = database.locales.filter { tag -> generateSequence(tag, database::parentOf).last() != "und" }
        lost shouldBe emptyList()
        database.parentOf(AUSTRIAN) shouldBe "de"
        database.parentOf("az-Cyrl") shouldBe "und"
        "$database" shouldBe "LocaleDatabase(locales=${database.locales.size})"
    }

    test("a locale holds only what differs from its parent") {
        database.formatsOf(AUSTRIAN) shouldContain "Jänner"
        (database.formatsOf(AUSTRIAN).length < database.formatsOf("de").length) shouldBe true
    }

    test("names are those of the locale and its parents") {
        val names = database.namesOf(AUSTRIAN)
        names["language.en"] shouldBe "Englisch"
        names["region.at"] shouldBe "Österreich"
        names["script.hant"] shouldBe "Traditionell"
    }

    test("the negotiation finds likely subtags, aliases, close languages and wider regions") {
        database.likely["zh-TW"] shouldBe "zh-Hant-TW"
        database.aliases["iw"] shouldBe "he"
        database.matches shouldContain ("gsw" to "de")
        database.regions["es-MX"] shouldBe "es-419"
        database.license shouldContain "UNICODE LICENSE V3"
    }

    test("a locale CLDR does not know is refused") {
        shouldThrow<IllegalArgumentException> { database.formatsOf("../parents") }
        shouldThrow<IllegalArgumentException> { database.namesOf("qqq") }
    }
})
