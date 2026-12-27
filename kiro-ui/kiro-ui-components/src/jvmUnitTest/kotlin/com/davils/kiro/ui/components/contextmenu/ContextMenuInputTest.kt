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

package com.davils.kiro.ui.components.contextmenu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo

private const val FIRST: String = "First"
private const val SECOND: String = "Second"
private const val RENAME: String = "Rename"
private const val FAR: Float = 150f

@Composable
private fun Area() {
    ContextMenu(menu = { item(label = RENAME, onClick = {}) }, modifier = Modifier.size(300.dp).testTag(TAG)) {
        Column { listOf(FIRST, SECOND).forEach { label -> Button(onClick = {}) { Text(label) } } }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.assertOpensAt(text: String) {
    settle()
    val row = onNodeWithText(RENAME).getBoundsInRoot()
    row.top shouldBeGreaterThanOrEqualTo onNodeWithText(text).getBoundsInRoot().bottom
    press(Key.Escape)
    settle()
    onNode(isPopup()).assertDoesNotExist()
    onNodeWithText(text, useUnmergedTree = false).assertIsFocused()
}

@OptIn(ExperimentalTestApi::class)
class ContextMenuInputTest : FunSpec({
    context("the keyboard") {
        test("opens the menu at the focused element with the menu key and returns the focus") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Area() } }

                onNodeWithText(SECOND).requestFocus()
                press(Key.Menu)
                assertOpensAt(SECOND)
            }
        }

        test("opens the menu at the focused element with Shift and F10") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Area() } }

                onNodeWithText(FIRST).requestFocus()
                onNodeWithText(FIRST).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.F10) } }
                assertOpensAt(FIRST)
            }
        }
    }

    context("a long touch") {
        test("opens the menu where the finger is") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Area() } }

                onNodeWithTag(TAG).performTouchInput { longClick(Offset(x = FAR, y = FAR)) }
                settle()
                onNodeWithText(RENAME).getBoundsInRoot().top shouldBeGreaterThanOrEqualTo FAR.dp
            }
        }
    }

    context("a screen reader") {
        test("finds an action that opens the menu") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Area() } }

                onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick))
                    .performSemanticsAction(SemanticsActions.OnLongClick)
                settle()
                onNodeWithText(RENAME).assertExists()
            }
        }
    }
})
