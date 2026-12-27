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

package com.davils.kiro.application.addon.translation.internal

import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.TranslationBuilder
import com.davils.kiro.application.addon.translation.config.LanguageSettings
import com.davils.kiro.application.addon.translation.fixture.AlpineLanguages
import com.davils.kiro.application.addon.translation.fixture.ShopLanguages
import com.davils.kiro.translation.core.tag.LanguageTag
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val DIALECT: String = "de-AT"

private fun spokenOf(isDraftAllowed: Boolean, region: String?, vararg wishes: String): Spoken {
    val builder = TranslationBuilder()
    builder.isDraftAllowed shouldBe false
    builder.languages(ShopLanguages)
    builder.isDraftAllowed = isDraftAllowed
    val system = SystemLocale(languages = wishes.map(LanguageTag::of), region = region)
    return Spoken(configuration = builder.build(), system = system)
}

class SpokenTest : FunSpec({
    test("without a choice the application speaks what the system wishes, with its region") {
        val spoken = spokenOf(isDraftAllowed = false, region = "CH", "ja", "gsw-CH", "en")
        "${spoken.formatsOf(LanguageChoice()).language}" shouldBe "de"
        spoken.formatsOf(LanguageChoice()).region shouldBe "CH"
        spoken.formatsOf(LanguageChoice(region = "AT")).region shouldBe "AT"
        "${spoken.formatsOf(LanguageChoice(language = LanguageTag.of("en"))).language}" shouldBe "en"
    }

    test("wishes nobody can fulfil lead to the source language") {
        val spoken = spokenOf(isDraftAllowed = false, region = null, "ja")
        "${spoken.formatsOf(LanguageChoice()).language}" shouldBe "en"
        spoken.formatsOf(LanguageChoice()).region shouldBe null
        spoken.isOffered(LanguageTag.of("ja")) shouldBe false
    }

    test("a draft is offered only where it is allowed") {
        val french = LanguageTag.of("fr")
        spokenOf(isDraftAllowed = false, region = null).isOffered(french) shouldBe false
        spokenOf(isDraftAllowed = true, region = null).isOffered(french) shouldBe true
    }

    test("the first report of the system tells a dialect from its language") {
        val builder = TranslationBuilder()
        builder.languages(AlpineLanguages)
        val system = SystemLocale(languages = listOf(LanguageTag.of("de-DE")), region = "DE", reported = null)
        val spoken = Spoken(configuration = builder.build(), system = system)
        val found = listOf("de-DE", DIALECT, "en").map { wish ->
            val changed = spoken.changedTo(languages = listOf(LanguageTag.of(wish)), region = null)
            "${changed.formatsOf(LanguageChoice()).language}"
        }
        found shouldBe listOf("de", DIALECT, "en")
    }

    test("a text of the settings is checked before it is used") {
        listOf("system", "de", DIALECT, "zh-Hant-TW").forEach { text ->
            LanguageSettings(language = text).isLanguageValid shouldBe true
        }
        LanguageSettings(language = "no language").isLanguageValid shouldBe false
        listOf("system", "DE", "419").forEach { text -> LanguageSettings(region = text).isRegionValid shouldBe true }
        listOf("de", "Germany", "41a", "D1", "").forEach { text ->
            LanguageSettings(region = text).isRegionValid shouldBe false
        }
        LanguageSettings().choice() shouldBe LanguageChoice()
        LanguageSettings.of(LanguageChoice()) shouldBe LanguageSettings()
        (LanguageSettings(language = "de") == LanguageSettings(language = "de", region = "DE")) shouldBe false
    }
})
