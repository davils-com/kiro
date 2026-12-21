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

package com.davils.kiro.ui.components.passwordinput

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Eye
import com.davils.kiro.ui.icons.lucide.EyeOff
import com.davils.kiro.ui.icons.lucide.Lock
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SHOW: String = "Show password"
private const val HIDE: String = "Hide password"

private val secret: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Password)

@OptIn(ExperimentalTestApi::class)
class PasswordInputTest : FunSpec({
    context("styles") {
        test("take the eye icons and the English labels of a theme without a language") {
            val style = PasswordInputStyles.Default.resolve(Theme.light())

            style.showIcon shouldBe Lucide.Eye
            style.hideIcon shouldBe Lucide.EyeOff
            style.showLabel shouldBe SHOW
            style.hideLabel shouldBe HIDE
        }
    }

    context("visibility") {
        test("starts hidden, toggles and describes itself") {
            val visibility = PasswordVisibility()

            visibility.isVisible shouldBe false
            visibility.toggle()
            visibility.isVisible shouldBe true
            visibility.toString() shouldBe "PasswordVisibility(isVisible=true)"
            PasswordVisibility(isInitiallyVisible = true).isVisible shouldBe true
        }
    }

    context("password input") {
        test("hides what is typed until its button is pressed, and hides it again") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var value by remember { mutableStateOf("secret") }
                        PasswordInput(value = value, onValueChange = { changed -> value = changed })
                    }
                }

                onNode(hasSetTextAction()).assert(secret)
                onNodeWithContentDescription(SHOW).performClick()
                onNode(hasSetTextAction()).assert(!secret)
                onNodeWithText("secret").assertExists()
                onNodeWithContentDescription(HIDE).performClick()
                onNode(hasSetTextAction()).assert(secret)
            }
        }

        test("reports what is typed") {
            val typed = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed { PasswordInput(value = "", onValueChange = record) }
                }

                onNode(hasSetTextAction()).performTextInput("hunter2")
            }

            typed shouldBe "hunter2"
        }

        test("follows a visibility of the caller and a disabled field disables its button") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val visibility = remember { PasswordVisibility(isInitiallyVisible = true) }
                        PasswordInput(value = "open", onValueChange = {}, enabled = false, visibility = visibility)
                    }
                }

                onNodeWithText("open").assert(!secret)
                onNodeWithText("open").assertIsNotEnabled()
                onNodeWithContentDescription(HIDE).assertIsNotEnabled()
            }
        }

        test("shows a changed style: icons and labels") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = passwordInputStyle().copy(showIcon = Lucide.Lock, showLabel = "Reveal")
                        PasswordInput(value = "", onValueChange = {}, style = changed)
                    }
                }

                onNodeWithContentDescription("Reveal").assertExists()
                onNodeWithContentDescription(SHOW).assertDoesNotExist()
            }
        }

        test("offers its button for a group of one's own") {
            runComposeUiTest {
                setContent {
                    Themed { PasswordInputToggle(visibility = rememberPasswordVisibility()) }
                }

                onNodeWithContentDescription(SHOW).performClick()
                onNodeWithContentDescription(HIDE).assertExists()
            }
        }
    }
})
