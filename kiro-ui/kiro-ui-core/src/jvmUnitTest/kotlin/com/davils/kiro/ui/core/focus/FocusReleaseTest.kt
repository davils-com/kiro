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

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec

private const val FIELD: String = "field"

private const val SPACE: String = "space"

private const val BUTTON: String = "button"

private const val FAR: Float = 60f

@OptIn(ExperimentalTestApi::class)
private fun releasing(modifier: Modifier, block: ComposeUiTest.() -> Unit) {
    runComposeUiTest {
        setContent {
            Column(modifier) {
                BasicTextField(state = rememberTextFieldState("14"), modifier = Modifier.size(50.dp).testTag(FIELD))
                Box(Modifier.size(100.dp).testTag(SPACE))
                Box(
                    Modifier
                        .size(50.dp)
                        .testTag(BUTTON)
                        .pointerInput(Unit) { detectTapGestures {} },
                )
            }
        }
        onNodeWithTag(FIELD).performMouseInput { click() }
        onNodeWithTag(FIELD).assertIsFocused()
        block()
    }
}

@OptIn(ExperimentalTestApi::class)
class FocusReleaseTest : FunSpec({
    context("a press beside every element") {
        test("takes the focus") {
            releasing(Modifier.releaseFocusOnPress()) {
                onNodeWithTag(SPACE).performMouseInput { click() }
                onNodeWithTag(FIELD).assertIsNotFocused()
            }
        }

        test("leaves the focus while it is not enabled") {
            releasing(Modifier.releaseFocusOnPress(isEnabled = false)) {
                onNodeWithTag(SPACE).performMouseInput { click() }
                onNodeWithTag(FIELD).assertIsFocused()
            }
        }

        test("leaves the focus when it ends far away as a drag out of the content") {
            releasing(Modifier.releaseFocusOnPress()) {
                onNodeWithTag(SPACE).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = FAR * 2, y = 0f))
                    release()
                }
                onNodeWithTag(FIELD).assertIsFocused()
            }
        }
    }

    context("a press that an element handles") {
        test("is left to the element") {
            releasing(Modifier.releaseFocusOnPress()) {
                onNodeWithTag(BUTTON).performMouseInput { click() }
                onNodeWithTag(FIELD).assertIsFocused()
                onNodeWithTag(FIELD).performMouseInput { click() }
                onNodeWithTag(FIELD).assertIsFocused()
            }
        }

        test("takes the focus as soon as it begins where every press does") {
            releasing(Modifier.releaseFocusOnPress(isEveryPressTaken = true)) {
                onNodeWithTag(BUTTON).performMouseInput {
                    moveTo(center)
                    press()
                }
                onNodeWithTag(FIELD).assertIsNotFocused()
                onNodeWithTag(BUTTON).performMouseInput { release() }
            }
        }
    }
})
