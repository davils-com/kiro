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
@file:OptIn(DavilsInternal::class, ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.desktop.fixture.NoExit
import com.davils.kiro.application.addon.desktop.fixture.WAIT
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.testing.accessibilityFindingsOf
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.testing.DetachedWindowHost
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlin.time.Duration.Companion.milliseconds

private const val GOOD: String = "correct horse"

private val Create: PassphraseRequest = PassphraseRequest(PassphrasePurpose.Create, minimumLength = 12)

private val Unlock: PassphraseRequest = PassphraseRequest(PassphrasePurpose.Unlock)

@OptIn(ExperimentalTestApi::class)
private fun asking(
    request: PassphraseRequest,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    test: ComposeUiTest.(Deferred<PassphraseAnswer>) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    runComposeUiTest {
        val dialog = PassphraseDialog()
        var isShown by mutableStateOf(true)
        setContent {
            CompositionLocalProvider(LocalWindowHost provides DetachedWindowHost()) {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    if (isShown) with(dialog) { NoExit.Content() }
                }
            }
        }
        waitForIdle()
        val answer = scope.async { dialog.ask(request) }
        waitUntil(timeoutMillis = WAIT) { nodesOf(hasSetTextAction()).isNotEmpty() }
        test(answer)
        isShown = false
        waitUntil(timeoutMillis = WAIT) { answer.isCompleted }
    }
    scope.cancel()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.nodesOf(matcher: SemanticsMatcher): List<SemanticsNode> =
    onAllNodes(matcher).fetchSemanticsNodes()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.enter(index: Int, text: String) {
    onAllNodes(hasSetTextAction())[index].performTextInput(text)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.textOf(answer: Deferred<PassphraseAnswer>): String? {
    waitUntil(timeoutMillis = WAIT) { answer.isCompleted }
    val given = answer.getCompleted() as? PassphraseAnswer.Given
    return given?.run { characters.concatToString() }
}

@OptIn(ExperimentalTestApi::class)
class PassphraseDialogTest : FunSpec({
    context("the question for a passphrase") {
        test("takes a new one only when it is long enough and entered twice") {
            asking(Create) { answer ->
                enter(index = 0, text = GOOD)
                enter(index = 1, text = "correct")
                onNodeWithText("Save").performClick()
                val _ = onNodeWithText("The two entries differ.").assertExists()
                enter(index = 1, text = " horse")
                onNodeWithText("Save").performClick()
                textOf(answer) shouldBe GOOD
            }
        }

        test("takes the one that was chosen before, with the key Enter") {
            asking(Unlock) { answer ->
                enter(index = 0, text = "a")
                onAllNodes(hasSetTextAction())[0].performKeyInput { pressKey(Key.Enter) }
                textOf(answer) shouldBe "a"
            }
        }

        test("is cancelled by the key Enter on its button") {
            asking(Unlock) { answer ->
                enter(index = 0, text = "a")
                val button = onNodeWithText("Cancel")
                button.requestFocus().performKeyInput { pressKey(Key.Enter) }
                waitUntil(timeoutMillis = WAIT) { answer.isCompleted }
                answer.getCompleted() shouldBe PassphraseAnswer.Cancelled
            }
        }

        test("tells that the last one was wrong, and never shows what is entered") {
            asking(PassphraseRequest(purpose = PassphrasePurpose.Unlock, attempt = 2)) { _ ->
                val _ = onNodeWithText("This passphrase is wrong.").assertExists()
                enter(index = 0, text = GOOD)
                val secret = SemanticsMatcher.keyIsDefined(SemanticsProperties.Password)
                val field = nodesOf(secret).single()
                field.config[SemanticsProperties.EditableText].text shouldBe "\u2022".repeat(GOOD.length)
            }
        }

        test("is cancelled by its button and when the application ends") {
            asking(Unlock) { answer ->
                onNodeWithText("Cancel").performClick()
                textOf(answer) shouldBe null
                answer.getCompleted() shouldBe PassphraseAnswer.Cancelled
            }
            asking(Unlock) { answer -> answer.isCompleted shouldBe false }
        }

        test("has no finding for people who use a screen reader or the keyboard") {
            listOf(Create, Unlock).forEach { request ->
                asking(request) { _ ->
                    val nodes = nodesOf(hasSetTextAction())
                    accessibilityFindingsOf(nodes) shouldBe emptyList()
                }
            }
        }

        test("cannot be asked where no window is shown") {
            PassphraseDialog(patience = 20.milliseconds).ask(Unlock) shouldBe PassphraseAnswer.Unavailable
        }
    }
})
