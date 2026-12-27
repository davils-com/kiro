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

package com.davils.kiro.ui.components.hovercard

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

private const val TRIGGER: String = "Pump 4"
private const val CARD: String = "Running since Monday"
private const val WAIT_MILLIS: Long = 2000

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.reach() {
    setContent { Themed { HoverCard(trigger = { Button(onClick = {}) { Text(TRIGGER) } }) { Text(CARD) } } }
    onNodeWithText(TRIGGER).requestFocus()
    mainClock.advanceTimeBy(WAIT_MILLIS)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class HoverCardFocusTest : FunSpec({
    context("a hover card") {
        test("opens while its trigger has the focus and closes with the Escape key") {
            runComposeUiTest {
                reach()
                onNodeWithText(CARD).assertExists()

                onNodeWithText(TRIGGER).performKeyInput { pressKey(Key.Escape) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()

                onNodeWithText(CARD).assertDoesNotExist()
                onNodeWithText(TRIGGER).assertIsFocused()
            }
        }
    }
})
