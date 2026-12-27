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

package com.davils.kiro.application.addon.translation

import com.davils.kiro.application.addon.system.EventSource
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.translation.fixture.FakeSystem
import com.davils.kiro.application.addon.translation.fixture.Greeting
import com.davils.kiro.application.addon.translation.fixture.ShopLanguages
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.version.SemanticVersion
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val PATIENCE: Duration = 5.seconds

private const val HALLO: String = "Hallo"

private const val ROUNDS: Int = 5_000

private const val AUSTRIA: String = "AT"

private val AT: Instant = Instant.fromEpochSeconds(1_000)

private fun localeOf(locales: List<LanguageTag>, region: String): SystemEvent =
    SystemEvent.LocaleChanged(source = EventSource.Os, observedAt = AT, locales = locales, region = region)

private val GERMAN: LanguageTag = LanguageTag.of("de")

private val ENGLISH: LanguageTag = LanguageTag.of("en")

private val FRENCH: LanguageTag = LanguageTag.of("fr")

private fun workers(dispatcher: CoroutineDispatcher = Dispatchers.Default): CoroutineDispatcher = dispatcher

private suspend fun translated(
    configure: TranslationBuilder.() -> Unit = {},
    system: FakeSystem? = null,
    block: suspend (application: Application, translator: Translator) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob())
    val application = kiro(scope) {
        identity {
            name = "studio"
            version = SemanticVersion(major = 1, minor = 0, patch = 0)
        }
        kaddon {
            install(Translation) {
                languages(ShopLanguages)
                configure()
            }
            system?.let { found -> install(found.addon()) }
        }
    }
    application.start().failureOrNull() shouldBe null
    block(application, checkNotNull(application.host.addons.find(Translation)))
    application.stop().isClean shouldBe true
    scope.cancel()
}

class TranslationTest : FunSpec({
    test("an application speaks the language the user chooses, at once") {
        translated { application, translator ->
            translator.choose(LanguageChoice(language = GERMAN, region = AUSTRIA)) shouldBe true
            eventually(PATIENCE) { application.formats.value.region shouldBe AUSTRIA }
            Greeting.text(application.formats.value) shouldBe HALLO
            translator.choice.value shouldBe LanguageChoice(language = GERMAN, region = AUSTRIA)
            translator.choose(LanguageChoice(language = LanguageTag.of("en"))) shouldBe true
            eventually(PATIENCE) { Greeting.text(application.formats.value) shouldBe "Hello" }
            translator.enforcement.value shouldBe false
            "$translator" shouldBe "Translator(en)"
        }
    }

    test("a language that is not offered leads to the one its speakers understand") {
        translated { application, translator ->
            translator.choose(LanguageChoice(language = LanguageTag.of("gsw-CH"))) shouldBe true
            eventually(PATIENCE) { application.formats.value.language.tag shouldBe GERMAN }
        }
    }

    test("a draft is spoken only where the application allows it") {
        translated { application, translator ->
            translator.choices.map { language -> "$language" } shouldBe listOf("en", "de")
            translator.choose(LanguageChoice(language = FRENCH)) shouldBe true
            eventually(PATIENCE) { translator.choice.value.language shouldBe FRENCH }
            (application.formats.value.language.tag == FRENCH) shouldBe false
        }
        translated(configure = { isDraftAllowed = true }) { application, translator ->
            translator.choices.size shouldBe translator.languages.all.size
            translator.choose(LanguageChoice(language = FRENCH)) shouldBe true
            eventually(PATIENCE) { Greeting.text(application.formats.value) shouldBe "Bonjour" }
        }
    }

    test("a change of the languages of the system renegotiates the language while it follows the system") {
        val system = FakeSystem()
        translated(system = system) { application, translator ->
            system.emit(localeOf(listOf(GERMAN), "CH"))
            eventually(PATIENCE) { Greeting.text(application.formats.value) shouldBe HALLO }
            application.formats.value.region shouldBe "CH"
            system.emit(SystemEvent.ScreenLocked(EventSource.Os, AT))
            system.emit(localeOf(listOf(LanguageTag.of("en")), "US"))
            eventually(PATIENCE) { Greeting.text(application.formats.value) shouldBe "Hello" }
            translator.choose(LanguageChoice(language = GERMAN, region = AUSTRIA)) shouldBe true
            eventually(PATIENCE) { application.formats.value.region shouldBe AUSTRIA }
            system.emit(localeOf(listOf(LanguageTag.of("en")), "GB"))
            delay(200.milliseconds)
            Greeting.text(application.formats.value) shouldBe HALLO
            application.formats.value.region shouldBe AUSTRIA
        }
    }

    test("the last choice holds however often the system changes at the same moment") {
        val system = FakeSystem()
        val workers = workers()
        translated(system = system) { application, translator ->
            repeat(ROUNDS) { round ->
                val choice = LanguageChoice(language = GERMAN.takeIf { round % 2 == 0 } ?: ENGLISH)
                val region = "CH".takeIf { round % 2 == 0 } ?: "GB"
                coroutineScope {
                    launch(workers) { system.emit(localeOf(listOf(ENGLISH), region)) }
                    launch(workers) { translator.choose(choice) shouldBe true }
                }
                withTimeout(PATIENCE) {
                    val _ = application.formats.first { formats -> formats.region == region }
                    val _ = translator.choice.first { spoken -> spoken == choice }
                }
            }
        }
    }

    test("a description without languages is refused") {
        val refusal = shouldThrow<ValidationException> { TranslationBuilder().build() }
        refusal.report.violations.map { found -> found.code } shouldBe listOf(ViolationCodes.MISSING_LANGUAGES)
    }

    test("choices and the description show what they hold") {
        LanguageChoice(language = GERMAN).hashCode() shouldBe LanguageChoice(language = GERMAN).hashCode()
        "${LanguageChoice(region = "DE")}" shouldBe "LanguageChoice(language=system, region=DE)"
        val builder = TranslationBuilder()
        builder.languages(ShopLanguages)
        "${builder.build()}" shouldBe "TranslationConfiguration(languages=3, isDraftAllowed=false)"
    }
})
