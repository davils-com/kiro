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

package com.davils.kiro.ui.code.environment

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.rest
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val KEY: String = "sk-live-4f9a1c"
private const val URL: String = "postgres://app@db.internal/orders"
private const val HIDDEN: String = "Hidden value"
private const val SHOW_KEY: String = "Show value of API_KEY"
private const val PORT: String = "PORT"
private const val HELD: Int = 100
private const val PATIENCE: Long = 20_000L

private val variables: List<EnvironmentVariable> = listOf(
    EnvironmentVariable(name = "API_KEY", value = KEY, isRequired = true),
    EnvironmentVariable(name = "DATABASE_URL", value = URL),
    EnvironmentVariable(name = "SENTRY_DSN"),
)

@OptIn(ExperimentalTestApi::class)
class EnvironmentVariablesTest : FunSpec({
    val light = Theme.light()
    val styles = EnvironmentVariablesStyles.Default

    context("styles") {
        test("derive the card, the type and the mask from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.valueStyle.fontFamily shouldBe light.typography.families.mono
            style.maskColor shouldBe light.colors.content.subtle
            style.requiredTone shouldBe light.colors.status.warning
            style.maskCharacter shouldBe '•'
            style.maskLength.shouldBe(expected = 12)
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.showLabel(PORT) shouldBe "Show value of PORT"
            english.hideLabel(PORT) shouldBe "Hide value of PORT"
            english.copyLabel(PORT) shouldBe "Copy value of PORT"
            german.showAllLabel shouldBe "Werte anzeigen"
            german.copyLabel(PORT) shouldBe "Wert von PORT kopieren"
        }
    }

    context("environment variables") {
        test("hide every value behind the same mask and say nothing about it") {
            val announcer = AnnouncerMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides announcer) {
                            EnvironmentVariables(variables = variables)
                        }
                    }
                }

                onNodeWithText("Environment variables").assertExists()
                onNodeWithText("API_KEY").assertExists()
                onNodeWithText("Required").assertExists()
                onNodeWithText("Not set").assertExists()
                onNodeWithText(KEY).assertDoesNotExist()
                onNodeWithText(URL).assertDoesNotExist()
                onAllNodesWithContentDescription(HIDDEN).fetchSemanticsNodes().size shouldBe 2
                onNodeWithContentDescription(SHOW_KEY).performClick()
                waitForIdle()
                onNodeWithText(KEY).assertExists()
                onNodeWithText(URL).assertDoesNotExist()
                rest()
                onNodeWithContentDescription("Hide value of API_KEY").performClick()
                waitForIdle()
                onNodeWithText(KEY).assertDoesNotExist()
            }

            announcer.announcements.shouldBeEmpty()
        }

        test("show every value with one switch, which rests the buttons of the rows") {
            val visibility = EnvironmentVisibility()

            runComposeUiTest {
                setContent { Themed { EnvironmentVariables(variables = variables, visibility = visibility) } }

                onNodeWithContentDescription("Show values").performClick()
                waitForIdle()
                onNodeWithText(KEY).assertExists()
                onNodeWithText(URL).assertExists()
                onNodeWithContentDescription("Hide value of API_KEY").assertIsNotEnabled()
            }

            visibility.isAllShown shouldBe true
            visibility.shown shouldBe emptySet()
        }

        test("take a copied value off the clipboard again, also when they are not shown any more") {
            val clipboard = TransferClipboardMock()
            var isShown by mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            val style = environmentVariablesStyle().copy(secretDuration = HELD.milliseconds)
                            if (isShown) EnvironmentVariables(variables = variables, style = style)
                        }
                    }
                }
                onNodeWithContentDescription("Copy value of DATABASE_URL").performClick()
                waitForIdle()
                clipboard.isSensitive shouldBe true
                isShown = false
                waitUntil(timeoutMillis = PATIENCE) { clipboard.content == null }
            }
        }

        test("copy a value only when its button is pressed") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            EnvironmentVariables(variables = variables, title = "Production")
                        }
                    }
                }

                onNodeWithText("Production").assertExists()
                clipboard.content shouldBe null
                onNodeWithContentDescription("Copy value of DATABASE_URL").performClick()
                waitForIdle()
                onNodeWithText(URL).assertDoesNotExist()
            }

            clipboard.content?.text shouldBe URL
            clipboard.isSensitive shouldBe true
        }

        test("show a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = environmentVariablesStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            hiddenLabel = "Secret",
                            maskLength = 3,
                        )
                        EnvironmentVariables(variables = variables, modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                cornerOf(TAG) shouldBe Color.Red
                onAllNodesWithContentDescription("Secret").fetchSemanticsNodes().size shouldBe 2
            }
        }
    }
})
