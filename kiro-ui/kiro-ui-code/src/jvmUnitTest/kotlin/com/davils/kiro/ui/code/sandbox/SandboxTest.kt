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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.code.primitive.neutralTone
import com.davils.kiro.ui.components.codeblock.CodeHighlighter
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val CODE: String = "fun main() = println(42)"
private const val TITLE: String = "main.kt"
private const val OUTPUT: String = "Output"

@OptIn(ExperimentalTestApi::class)
class SandboxTest : FunSpec({
    val light = Theme.light()
    val styles = SandboxStyles.Default

    context("styles") {
        test("derive the card, the badge tones and the code from the tokens of the theme") {
            val style = styles.resolve(light)
            val tones = light.colors.status

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe light.spacing(steps = 3f)
            style.gap shouldBe light.spacing(steps = 2f)
            style.titleStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.statusTone(SandboxStatus.Pending) shouldBe light.neutralTone()
            style.statusTone(SandboxStatus.Running) shouldBe tones.info
            style.statusTone(SandboxStatus.Completed) shouldBe tones.success
            style.statusTone(SandboxStatus.Failed) shouldBe tones.critical
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            SandboxStatus.entries.map(english.statusLabel) shouldBe listOf("Pending", "Running", "Completed", "Failed")
            german.statusLabel(SandboxStatus.Failed) shouldBe "Fehlgeschlagen"
            german.outputLabel shouldBe "Ausgabe"
            english.code.copyLabel shouldBe "Copy code"
            english.emptyLabel shouldBe "No output yet"
        }
    }

    context("sandbox") {
        test("shows the code with its title and state, copies it and switches to the default output") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            Sandbox(title = TITLE, status = SandboxStatus.Running, code = CODE)
                        }
                    }
                }

                onNodeWithText(TITLE).assertExists()
                onNodeWithText("Running").assertExists()
                onNodeWithText(CODE).assertExists()
                onNodeWithContentDescription("Copy code").performClick()
                onNodeWithText(OUTPUT).performClick()
                waitForIdle()
                onNodeWithText("No output yet").assertExists()
            }

            clipboard.content?.text shouldBe CODE
        }

        test("hides and shows the tabs at its header and keeps them in its state") {
            val state = SandboxState(isInitiallyExpanded = true, initialTab = SandboxTab.Output)

            runComposeUiTest {
                setContent {
                    Themed {
                        Sandbox(title = TITLE, status = SandboxStatus.Completed, code = CODE, state = state) {
                            Text(text = "42")
                        }
                    }
                }

                onNodeWithText("42").assertExists()
                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNodeWithText("42").assertDoesNotExist()
                state.isExpanded shouldBe false
                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNodeWithText("42").assertExists()
            }

            state.toString() shouldBe "SandboxState(isExpanded=true, tab=Output)"
        }

        test("colors its code through the highlighter and shows a changed style") {
            val marked = CodeHighlighter { line -> AnnotatedString(line.uppercase()) }

            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = sandboxStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            codeLabel = "Source",
                            statusLabel = { status -> "state ${status.name}" },
                        )
                        Sandbox(
                            title = TITLE,
                            status = SandboxStatus.Pending,
                            code = CODE,
                            modifier = Modifier.testTag(TAG),
                            highlighter = marked,
                            style = changed,
                        )
                    }
                }

                onNodeWithText(CODE.uppercase()).assertExists()
                onNodeWithText("state Pending").assertExists()
                cornerOf(TAG) shouldBe Color.Red
            }
        }
    }
})
