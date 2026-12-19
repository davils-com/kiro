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

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.config.internal.KeptLanguage
import com.davils.kiro.application.addon.translation.fixture.ShopLanguages
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TranslationLogTest : FunSpec({
    test("the log names the language and the region, and warns about a language that is not offered") {
        val logger = RecordingLogger()
        val log = TranslationLog(logger)
        log.spoken(Formats(language = ShopLanguages.source, region = "DE"))
        log.spoken(Formats(ShopLanguages.source))
        log.notOffered(LanguageTag.of("ja"))
        logger.records.map { record -> record.level } shouldBe listOf(LogLevel.Info, LogLevel.Info, LogLevel.Warn)
        logger.records.map { record -> record.message } shouldBe listOf(
            "The application speaks a language",
            "The application speaks a language",
            "The chosen language is not offered, so the closest one is spoken",
        )
    }

    test("the stores show the choice they hold, and one without a configuration keeps nothing") {
        val kept = KeptLanguage()
        "$kept" shouldBe "KeptLanguage(LanguageChoice(language=system, region=system))"
        kept.keep(LanguageChoice(region = "DE")) shouldBe false
        "${ForgottenLanguage()}" shouldBe "ForgottenLanguage(LanguageChoice(language=system, region=system))"
    }
})
