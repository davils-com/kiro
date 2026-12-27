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

package com.davils.kiro.ui.web

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.web.fixture.FakeEngine
import com.davils.kiro.ui.web.fixture.FakePage
import com.davils.kiro.ui.web.fixture.FakeView
import com.davils.kiro.ui.web.fixture.SpokenTags
import com.davils.kiro.ui.web.fixture.Themed
import com.davils.kiro.ui.web.fixture.formatsOf
import com.davils.kiro.ui.web.fixture.themeOf
import com.davils.kiro.ui.web.texts.WebTexts
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.rememberWebViewState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val ORIGIN: String = "https://kiro.example"

private fun textsOf(formats: Formats): List<String> {
    val dialog = WebTexts.dialog
    val failure = WebTexts.failure
    val asking = listOf(dialog.title, dialog.titleOf(origin = ORIGIN), dialog.titleUnknown, dialog.answer)
    val choices = listOf(dialog.accept, dialog.cancel, dialog.silence, failure.retry)
    val refusals = listOf(WebTexts.page.label, failure.title, failure.notAllowed, failure.notTrusted)
    val mishaps = listOf(
        failure.crashed,
        failure.tooLarge,
        failure.engineMissing,
        failure.unsupported,
        failure.notLoaded,
    )
    val messages = listOf(asking, choices, refusals, mishaps).flatten()
    return messages.map { message -> message.text(formats) }
}

class TranslatedWebTest : FunSpec({
    test("a draft shows only where it is allowed, and every language has every text") {
        textsOf(formatsOf("fr")) shouldContainExactly textsOf(formatsOf("en"))
        val spoken = SpokenTags.map { tag -> textsOf(formatsOf(tag = tag, isDraftAllowed = true)) }
        spoken.distinct().size shouldBe SpokenTags.size
        spoken.flatten().all(String::isNotBlank) shouldBe true
    }

    test("a page, its question and its failure change the language while they show") {
        val page = FakePage(FakeView())
        val engine = FakeEngine(page)
        var tag by mutableStateOf("en")

        runComposeUiTest {
            setContent { Themed(themeOf(tag)) { WebView(rememberWebViewState(engine = engine)) } }
            page.state.value = WebPageState(
                dialog = WebDialog(kind = WebDialogKind.Question, origin = null, text = "Hello", suggestion = "") {},
                failure = WebFailure(WebFailureReason.Crashed),
            )
            waitForIdle()
            tag = "de"
            waitForIdle()
            onNodeWithContentDescription("Webseite").assertExists()
            onNodeWithText("Eine Seite ohne Adresse meldet").assertExists()
            onNodeWithText("Abbrechen").assertExists()
            onNodeWithText("Erneut versuchen").assertExists()
        }
    }
})
