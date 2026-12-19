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

package com.davils.kiro.ui.window

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kiro.ui.window.application.ApplicationMenuLabels
import com.davils.kiro.ui.window.application.applicationMenuLabels
import com.davils.kiro.ui.window.splash.SplashStepStatus
import com.davils.kiro.ui.window.splash.splashLabelsOf
import com.davils.kiro.ui.window.titlebar.windowLabelsOf
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val LIMIT: Int = 99

private val TAGS: List<String> = listOf("en", "de", "fr", "es", "it", "nl", "pl", "tr", "ar")

private fun formatsOf(tag: String, isDraftAllowed: Boolean = false): Formats = Formats(
    language = Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = ""),
        regions = emptyMap(),
    ),
    isDraftAllowed = isDraftAllowed,
)

private fun textsOf(formats: Formats): List<String> {
    val splash = splashLabelsOf(formats)
    val window = windowLabelsOf(formats)
    return listOf(splash.starting, splash.close, splash.retry, splash.version("2.0")) +
        SplashStepStatus.entries.map(splash.status) +
        listOf(window.minimize, window.maximize, window.restore, window.close, window.notifications)
}

@OptIn(ExperimentalTestApi::class)
class TranslatedWindowTest : FunSpec({
    test("the title bar and the splash screens speak the language of their theme") {
        textsOf(formatsOf("de")) shouldContainExactly listOf(
            "Wird gestartet…",
            "Schließen",
            "Erneut versuchen",
            "Version 2.0",
            "Ausstehend",
            "Läuft",
            "Fertig",
            "Fehlgeschlagen",
            "Übersprungen",
            "Minimieren",
            "Maximieren",
            "Wiederherstellen",
            "Schließen",
            "Mitteilungen",
        )
    }

    test("a draft shows only where it is allowed, and every language has every text") {
        textsOf(formatsOf("fr")) shouldContainExactly textsOf(formatsOf("en"))
        val spoken = TAGS.map { tag -> textsOf(formatsOf(tag = tag, isDraftAllowed = true)) }
        spoken.distinct().size shouldBe TAGS.size
        spoken.flatten().all(String::isNotBlank) shouldBe true
    }

    test("a badge counts up to its limit, and equal languages have equal texts") {
        val labels = windowLabelsOf(formatsOf("de"))
        labels.badge(LIMIT, LIMIT) shouldBe "99"
        labels.badge(LIMIT + 1, LIMIT) shouldBe "99+"
        val language = formatsOf("de").language
        windowLabelsOf(Formats(language)) shouldBe windowLabelsOf(Formats(language))
        windowLabelsOf(Formats(language)).hashCode() shouldBe windowLabelsOf(Formats(language)).hashCode()
        splashLabelsOf(Formats(language)) shouldBe splashLabelsOf(Formats(language))
        splashLabelsOf(Formats(language)).hashCode() shouldBe splashLabelsOf(Formats(language)).hashCode()
    }

    test("the application menu has its texts in the language of the application") {
        val shown = mutableListOf<ApplicationMenuLabels>()
        runComposeUiTest {
            setContent {
                shown += applicationMenuLabels()
                FormatsProvider(formats = formatsOf("de")) { shown += applicationMenuLabels() }
            }
        }
        shown.first() shouldBe ApplicationMenuLabels()
        shown.last() shouldBe ApplicationMenuLabels(about = "Über", settings = "Einstellungen…", quit = "Beenden")
    }
})
