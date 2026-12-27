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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.code.fixture.centerOf
import com.davils.kiro.ui.code.fixture.clickAt
import com.davils.kiro.ui.code.fixture.doubleClickAt
import com.davils.kiro.ui.code.fixture.pressAt
import com.davils.kiro.ui.code.fixture.release
import com.davils.kiro.ui.code.fixture.rest
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val RUN: String = "Run"
private const val STOP: String = "Stop"

@OptIn(ExperimentalTestApi::class)
class SandboxRunPressTest : FunSpec({
    test("a double click starts a run and does not stop it again") {
        val runner = Runner(SandboxStatus.Pending)
        runComposeUiTest {
            runner.showIn(this)
            val button = centerOf(onNode(hasClickAction()))
            doubleClickAt(button)
            runner.presses shouldBe listOf(RUN)
            rest()
            clickAt(button)
        }

        runner.presses shouldBe listOf(RUN, STOP)
    }

    test("a double click asks once for a run that takes a while to start") {
        val runner = Runner(SandboxStatus.Pending)
        runComposeUiTest {
            runner.showIn(test = this, isAnswering = false)
            doubleClickAt(centerOf(onNode(hasClickAction())))
        }

        runner.presses shouldBe listOf(RUN)
    }

    test("a run that ends while its button is pressed does not start again") {
        val runner = Runner(SandboxStatus.Running)
        runComposeUiTest {
            runner.showIn(this)
            pressAt(centerOf(onNode(hasClickAction())))
            runner.status = SandboxStatus.Completed
            rest()
            release()
        }

        runner.presses shouldBe emptyList()
    }

    test("the button keeps the focus when it changes, and a key pressed twice acts once") {
        val runner = Runner(SandboxStatus.Pending)
        runComposeUiTest {
            runner.showIn(this)
            val run = onNode(hasClickAction())
            run.requestFocus()
            run.performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
            val stop = onNode(hasClickAction().and(hasText(STOP)))
            stop.assertIsFocused()
            stop.performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }

        runner.presses shouldBe listOf(RUN)
    }
})
