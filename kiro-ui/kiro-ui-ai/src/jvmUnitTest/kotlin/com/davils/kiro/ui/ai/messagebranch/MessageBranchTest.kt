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

package com.davils.kiro.ui.ai.messagebranch

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PREVIOUS: String = "Previous version"
private const val NEXT: String = "Next version"
private const val THREE: Int = 3

@OptIn(ExperimentalTestApi::class)
class MessageBranchTest : FunSpec({
    context("styles") {
        test("take ghost icon buttons, chevrons and the sizes and subtle color of the theme") {
            val theme = Theme.light()
            val style = MessageBranchStyles.Default.resolve(theme)

            style.button shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs)
            style.previousIcon shouldBe Lucide.ChevronLeft
            style.nextIcon shouldBe Lucide.ChevronRight
            style.gap shouldBe theme.sizes.xs.gap
            style.contentGap shouldBe theme.sizes.sm.gap
            style.textStyle.fontSize shouldBe theme.typography.scale.xs.fontSize
            style.textColor shouldBe theme.colors.content.subtle
        }

        test("speak English without a language and German in German") {
            val english = MessageBranchStyles.Default.resolve(Theme.light())
            val german = MessageBranchStyles.Default.resolve(conversationThemeIn("de"))

            english.previousLabel shouldBe PREVIOUS
            english.nextLabel shouldBe NEXT
            english.position(2, THREE) shouldBe "2 of 3"
            english.spoken(2, THREE) shouldBe "Version 2 of 3"
            german.previousLabel shouldBe "Vorherige Version"
            german.position(2, THREE) shouldBe "2 von 3"
            german shouldBe MessageBranchStyles.Default.resolve(conversationThemeIn("de"))
        }
    }

    context("selector") {
        test("steps to the next version, says it and disables a button at an end") {
            val announcer = AnnouncerMock()
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides announcer) {
                            var selected by remember { mutableIntStateOf(1) }
                            MessageBranchSelector(
                                count = THREE,
                                selected = selected,
                                onSelectedChange = { index -> selected = index },
                            )
                        }
                    }
                }

                onNodeWithText("2 of 3").assertExists()
                onNodeWithContentDescription("Version 2 of 3").assertExists()
                onNodeWithContentDescription(NEXT).performClick()
                onNodeWithText("3 of 3").assertExists()
                onNodeWithContentDescription(NEXT).assertIsNotEnabled()
                onNodeWithContentDescription(PREVIOUS).assertIsEnabled()
            }

            announcer.announcements shouldBe listOf("Version 3 of 3" to Urgency.Polite)
        }

        test("steps back to the previous version") {
            val chosen = runRecordingComposeUiTest(initial = -1) { record ->
                setContent {
                    Themed { MessageBranchSelector(count = THREE, selected = 1, onSelectedChange = record) }
                }

                onNodeWithContentDescription(PREVIOUS).performClick()
            }

            chosen shouldBe 0
        }

        test("shows nothing for a single version") {
            runComposeUiTest {
                setContent {
                    Themed { MessageBranchSelector(count = 1, selected = 0, onSelectedChange = {}) }
                }

                onNodeWithContentDescription(PREVIOUS).assertDoesNotExist()
                onNodeWithText("1 of 1").assertDoesNotExist()
            }
        }

        test("keeps its buttons from right to left") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            MessageBranchSelector(count = THREE, selected = 0, onSelectedChange = {})
                        }
                    }
                }

                onNodeWithContentDescription(PREVIOUS).assertIsNotEnabled()
                onNodeWithContentDescription(NEXT).assertIsEnabled()
            }
        }

        test("shows a changed style: its labels and its position") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = messageBranchStyle().copy(
                            nextLabel = "Newer answer",
                            position = { current, total -> "$current / $total" },
                        )
                        MessageBranchSelector(count = THREE, selected = 0, onSelectedChange = {}, style = changed)
                    }
                }

                onNodeWithContentDescription("Newer answer").assertExists()
                onNodeWithText("1 / 3").assertExists()
            }
        }
    }

    context("message branch") {
        test("shows the selected version with its selector, clamped to the versions") {
            runComposeUiTest {
                setContent {
                    Themed {
                        MessageBranch(
                            count = 2,
                            selected = THREE,
                            onSelectedChange = {},
                            align = MessageAlign.End,
                        ) { index -> Text("Answer ${index + 1}") }
                    }
                }

                onNodeWithText("Answer 2").assertExists()
                onNodeWithText("2 of 2").assertExists()
            }
        }
    }
})
