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

package com.davils.kiro.ui.web.view

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasRequestFocusAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.ui.components.alertdialog.alertDialogStyle
import com.davils.kiro.ui.web.fixture.FakeEngine
import com.davils.kiro.ui.web.fixture.FakePage
import com.davils.kiro.ui.web.fixture.TAG
import com.davils.kiro.ui.web.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.shouldBeLessThan

private const val ACCEPT: String = "OK"
private const val CANCEL: String = "Cancel"
private const val ANSWER: String = "Answer"
private const val SILENCE: String = "Block further messages"
private const val WORDS: String = "Leave this page?"
private const val SAYS: String = "This page says"
private const val LINES: Int = 600

private fun dialogOf(kind: WebDialogKind, answers: MutableList<String?>, origin: WebOrigin? = null): WebDialog =
    WebDialog(kind = kind, origin = origin, text = WORDS, suggestion = "Ada") { answer -> answers += answer }

private fun asking(dialog: WebDialog, test: ComposeUiTest.() -> Unit) {
    runComposeUiTest {
        setContent { Themed { WebDialogView(dialog) } }
        test()
    }
}

class WebDialogViewTest : FunSpec({
    test("says what a page says with nothing to refuse") {
        val answers = mutableListOf<String?>()

        asking(dialogOf(kind = WebDialogKind.Message, answers = answers, origin = WebOrigin.Application)) {
            onNodeWithText(SAYS).assertExists()
            onNodeWithText(WORDS).assertExists()
            onNodeWithText(CANCEL).assertDoesNotExist()
            onNode(hasSetTextAction()).assertDoesNotExist()
            onNodeWithText(ACCEPT).performClick()
        }

        answers shouldContainExactly listOf("Ada")
    }

    test("names the site that asks and takes a refusal") {
        val answers = mutableListOf<String?>()
        val origin = WebOrigin.parse("https://kiro.example")

        asking(dialogOf(kind = WebDialogKind.Question, answers = answers, origin = origin)) {
            onNodeWithText(text = "https://kiro.example", substring = true).assertExists()
            onNodeWithText(CANCEL).performClick()
        }

        answers shouldContainExactly listOf(null)
    }

    test("a page without an address is not taken for one of the application") {
        listOf(null, WebOrigin.Text).forEach { origin ->
            val dialog = dialogOf(kind = WebDialogKind.Message, answers = mutableListOf(), origin = origin)

            asking(dialog) {
                onNodeWithText("A page without an address says").assertExists()
                onNodeWithText(SILENCE).assertDoesNotExist()
            }
        }
    }

    test("a page that asks again can be told to stop") {
        val heard = mutableListOf<String?>()
        val dialog = WebDialog(
            kind = WebDialogKind.Question,
            origin = WebOrigin.Application,
            text = WORDS,
            suggestion = "",
            isRepeated = true,
            onSilence = { heard += "silence" },
        ) { answer -> heard += answer }

        asking(dialog) { onNodeWithText(SILENCE).performClick() }

        heard shouldContainExactly listOf("silence", null)
    }

    test("takes an answer that was typed") {
        val answers = mutableListOf<String?>()

        asking(dialogOf(kind = WebDialogKind.Input, answers = answers)) {
            onNodeWithContentDescription(ANSWER).performTextReplacement("Grace")
            onNodeWithText(ACCEPT).performClick()
        }

        answers shouldContainExactly listOf("Grace")
    }

    test("a long text scrolls by the keyboard while the answers stay in sight") {
        val dialog = WebDialog(
            kind = WebDialogKind.Message,
            origin = WebOrigin.Application,
            text = List(LINES) { WORDS }.joinToString(separator = " "),
            suggestion = "",
        ) { }

        asking(dialog) {
            val text = onNodeWithText(text = WORDS, substring = true)
            val area = onNode(hasContentDescription(SAYS) and hasRequestFocusAction())
            val before = text.fetchSemanticsNode().positionInRoot.y
            area.requestFocus()
            area.performKeyInput { pressKey(Key.MoveEnd) }
            waitForIdle()

            text.fetchSemanticsNode().positionInRoot.y shouldBeLessThan before
            onNodeWithText(ACCEPT).assertIsDisplayed()
        }
    }

    test("follows another style") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = alertDialogStyle()
                    WebDialogView(
                        dialog = dialogOf(kind = WebDialogKind.Message, answers = mutableListOf()),
                        modifier = Modifier.testTag(TAG),
                        style = style.copy(dialog = style.dialog.copy(footerContainer = Color.Red)),
                    )
                }
            }
            val image = onNodeWithTag(TAG).captureToImage()
            image.toPixelMap().buffer.toList() shouldContain Color.Red.toArgb()
        }
    }

    test("a view asks what its page asks") {
        val answers = mutableListOf<String?>()
        val page = FakePage()

        runComposeUiTest {
            setContent { Themed { WebView(rememberWebViewState(engine = FakeEngine(page))) } }
            page.state.value = WebPageState(dialog = dialogOf(kind = WebDialogKind.Question, answers = answers))
            waitForIdle()
            onNodeWithText(ACCEPT).performClick()
        }

        answers shouldContainExactly listOf("Ada")
    }
})
