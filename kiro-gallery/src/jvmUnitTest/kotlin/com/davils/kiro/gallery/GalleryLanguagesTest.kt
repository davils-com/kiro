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

package com.davils.kiro.gallery

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.core.kiro
import com.davils.kiro.gallery.shell.LanguageSelect
import com.davils.kiro.gallery.texts.GalleryLanguages
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.TextDirection
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

private const val WAIT: Long = 10_000

private const val ENGLISH: String = "en"

private const val BAVARIAN: String = "bar"

private const val BOARISCH: String = "Boarisch"

private val TAGS: List<String> = listOf(ENGLISH, "ar", "de", BAVARIAN, "fr")

@OptIn(ExperimentalTestApi::class)
class GalleryLanguagesTest : FunSpec({
    test("every language of the gallery has its texts, and a dialect takes the others from its fallback") {
        GalleryLanguages.all.map(Language::toString) shouldBe TAGS
        val shown = GalleryLanguages.all.associate { language ->
            language.toString() to GalleryTexts.shell.components(3).text(language)
        }
        shown.getValue(ENGLISH) shouldBe "3 components"
        shown.getValue("de") shouldBe "3 Komponenten"
        shown.getValue(BAVARIAN) shouldBe "3 Komponentn"
        val bavarian = GalleryLanguages.all.single { language -> language.tag == LanguageTag.of(BAVARIAN) }
        bavarian.nativeName shouldBe BOARISCH
        GalleryTexts.category.forms.text(bavarian) shouldBe "Formulare"
        GalleryLanguages.all[1].direction shouldBe TextDirection.RightToLeft
    }

    test("the list of the languages switches the interface at once") {
        val scope = CoroutineScope(SupervisorJob())
        val application = kiro(scope) {
            identity {
                name = "gallery"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            kaddon {
                install(Translation) {
                    languages(GalleryLanguages)
                    isDraftAllowed = true
                }
            }
        }
        application.start().failureOrNull() shouldBe null
        val translator = checkNotNull(application.host.addons.find(Translation))
        translator.choose(LanguageChoice(language = LanguageTag.of(ENGLISH))) shouldBe true
        runComposeUiTest {
            setContent {
                val formats by translator.formats.collectAsState()
                FormatsProvider(formats = formats) { ThemeProvider(Theme.light()) { LanguageSelect(translator) } }
            }
            waitUntil(timeoutMillis = WAIT) { translator.formats.value.language.tag == LanguageTag.of(ENGLISH) }
            onNodeWithContentDescription("Language").performClick()
            onNodeWithText(BOARISCH).performClick()
            waitUntil(timeoutMillis = WAIT) { translator.formats.value.language.tag == LanguageTag.of(BAVARIAN) }
            waitForIdle()
            onNodeWithContentDescription("Sprach").assertExists()
        }
        val _ = application.stop()
        scope.cancel()
    }
})
