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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.system.EventSource
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.translation.fixture.FakeSystem
import com.davils.kiro.application.addon.translation.fixture.ShopLanguages
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.util.Locale
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val SOURCE: String = "en"

private const val CATALAN: String = "ca-ES"

private const val GERMAN: String = "de"

private suspend fun startedIn(language: String, block: suspend (Application, FakeSystem) -> Unit) {
    val before = Locale.getDefault()
    val scope = CoroutineScope(SupervisorJob())
    val system = FakeSystem()
    Locale.setDefault(Locale.forLanguageTag(language))
    try {
        val application = kiro(scope) {
            identity {
                name = "studio"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            kaddon {
                install(Translation) { languages(ShopLanguages) }
                install(system.addon())
            }
        }
        application.start().failureOrNull() shouldBe null
        block(application, system)
        application.stop().isClean shouldBe true
    } finally {
        Locale.setDefault(before)
        scope.cancel()
    }
}

private suspend fun Application.afterChange(system: FakeSystem, region: String, vararg languages: String): String {
    val locales = languages.map(LanguageTag::of)
    val at = Instant.fromEpochSeconds(1)
    system.emit(SystemEvent.LocaleChanged(source = EventSource.Os, observedAt = at, locales = locales, region = region))
    val spoken = withTimeout(5.seconds) { formats.first { formats -> formats.region == region } }
    return "${spoken.language}"
}

class SystemLanguagesTest : FunSpec({
    test("at the start the JVM tells the first language of the system only") {
        startedIn(CATALAN) { application, _ -> "${application.formats.value.language}" shouldBe SOURCE }
        startedIn("de-CH") { application, _ -> "${application.formats.value.language}" shouldBe GERMAN }
    }

    test("the further languages of the system count from the start on, as soon as it tells them") {
        startedIn(CATALAN) { application, system ->
            system.locales.value = listOf(CATALAN, GERMAN).map(LanguageTag::of)
            withTimeout(5.seconds) { application.formats.first { formats -> "${formats.language}" == GERMAN } }
            application.afterChange(system, "FR", CATALAN, GERMAN) shouldBe GERMAN
        }
    }

    test("a system that was started anew is heard again") {
        startedIn(CATALAN) { application, _ ->
            val fresh = FakeSystem()
            application.host.unload(AddonId("com.davils.kiro.system")).failureOrNull() shouldBe null
            application.host.load(fresh.addon()).failureOrNull() shouldBe null
            application.afterChange(fresh, "AT", GERMAN) shouldBe GERMAN
        }
    }

    test("a change of the region leaves the language as it is") {
        startedIn(CATALAN) { application, system ->
            application.afterChange(system, "FR", CATALAN, GERMAN) shouldBe SOURCE
            application.afterChange(system, "CH", CATALAN, GERMAN) shouldBe SOURCE
        }
    }

    test("a change of the languages finds the closest one again") {
        startedIn(CATALAN) { application, system ->
            application.afterChange(system, "AT", GERMAN, CATALAN) shouldBe GERMAN
            application.afterChange(system, "ES", CATALAN) shouldBe SOURCE
            application.afterChange(system, "FR", CATALAN, GERMAN) shouldBe GERMAN
        }
    }
})
