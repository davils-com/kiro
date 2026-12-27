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

package com.davils.kiro.ui.ai.confirmation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.clickAt
import com.davils.kiro.ui.ai.fixture.doubleClickAt
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import com.davils.kiro.ui.ai.fixture.rest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val READ: String = "Read the report"
private const val WRITE: String = "Change the report"
private const val APPROVED: String = "Approved: $READ"
private const val APPROVE: String = "Approve"
private const val REJECT: String = "Reject"

@OptIn(ExperimentalTestApi::class)
class ConfirmationPressTest : FunSpec({
    test("a double click decides only the request that was there to read") {
        val requests = Requests(listOf(READ, WRITE))
        runComposeUiTest {
            requests.showIn(this)
            rest()
            val approve = centerOf(onNodeWithText(APPROVE))
            doubleClickAt(approve)
            requests.decided shouldBe listOf(APPROVED)
            rest()
            clickAt(approve)
        }

        requests.decided shouldBe listOf(APPROVED, "Approved: $WRITE")
    }

    test("a key pressed twice decides only the request that was there to read") {
        listOf(Key.Enter, Key.Spacebar).forEach { key ->
            val requests = Requests(listOf(READ, WRITE))
            runComposeUiTest {
                requests.showIn(this)
                rest()
                val approve = onNodeWithText(APPROVE)
                approve.requestFocus()
                approve.performKeyInput { pressKey(key) }
                waitForIdle()
                onNodeWithText(APPROVE).performKeyInput { pressKey(key) }
                waitForIdle()
            }

            requests.decided shouldBe listOf(APPROVED)
        }
    }

    test("a request is decided once, also while the decision is on its way") {
        val requests = Requests(listOf(READ))
        runComposeUiTest {
            requests.showIn(this) { }
            rest()
            val reject = centerOf(onNodeWithText(REJECT))
            val approve = centerOf(onNodeWithText(APPROVE))
            clickAt(approve)
            rest()
            clickAt(approve)
            rest()
            clickAt(reject)
        }

        requests.decided shouldBe listOf(APPROVED)
    }

    test("two requests with one text are two requests when each has its identifier") {
        val decided = mutableListOf<Int>()
        runComposeUiTest {
            val waiting = mutableStateListOf(1, 2)
            setContent {
                Themed {
                    waiting.firstOrNull()?.let { id ->
                        val decide = { _: Decision ->
                            decided += id
                            waiting.removeAt(0)
                            Unit
                        }
                        Confirmation(request = READ, decision = null, onDecide = decide, requestId = id)
                    }
                }
            }

            rest()
            val approve = centerOf(onNodeWithText(APPROVE))
            doubleClickAt(approve)
            decided shouldBe listOf(1)
            rest()
            clickAt(approve)
        }

        decided shouldBe listOf(1, 2)
    }

    test("a press does not decide a request that took the place of another one before the release") {
        val requests = Requests(listOf(READ, WRITE))
        runComposeUiTest {
            requests.showIn(this)
            rest()
            pressAt(centerOf(onNodeWithText(APPROVE)))
            requests.waiting.removeAt(0)
            rest()
            release()
        }

        requests.decided shouldBe emptyList()
    }

    test("a request that just appeared under the pointer is not decided at once") {
        val requests = Requests(listOf(READ))
        runComposeUiTest {
            requests.showIn(this)
            clickAt(centerOf(onNodeWithText(APPROVE)))
        }

        requests.decided shouldBe emptyList()
    }
})
