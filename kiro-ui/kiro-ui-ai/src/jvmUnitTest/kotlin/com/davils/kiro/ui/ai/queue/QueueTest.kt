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

package com.davils.kiro.ui.ai.queue

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Circle
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleDot
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val REMOVE: String = "Remove"
private const val SECTION: String = "Queued messages"
private const val FIRST: String = "Check the backup of db-02"
private const val SECOND: String = "Rotate the API keys"
private const val THREE: Int = 3
private const val EDGE: Int = 3

private fun stated(label: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, label)

@OptIn(ExperimentalTestApi::class)
class QueueTest : FunSpec({
    context("styles") {
        test("take the raised surface, the sizes of the theme, the marks of Lucide and roles for their colors") {
            val theme = Theme.light()
            val style = QueueStyles.Default.resolve(theme)

            style.container shouldBe theme.colors.surface.raised
            style.border.width shouldBe theme.borders.thin
            style.padding shouldBe theme.sizes.sm.gap
            style.headerHeight shouldBe theme.sizes.sm.height
            style.iconSize shouldBe theme.sizes.sm.icon
            style.itemPadding shouldBe theme.sizes.sm.padding
            style.itemHover shouldBe theme.colors.fill.hover
            style.count shouldBe BadgeStyles.Default.resolve(theme, BadgeVariant.Secondary)
            style.action shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs)
            style.pendingIcon shouldBe Lucide.Circle
            style.activeIcon shouldBe Lucide.CircleDot
            style.doneIcon shouldBe Lucide.CircleCheck
            style.activeColor shouldBe theme.colors.accent.solid
            style.doneColor shouldBe theme.colors.content.subtle
            style.doneDecoration shouldBe TextDecoration.LineThrough
        }

        test("speak English without a language and German in German") {
            val english = QueueStyles.Default.resolve(Theme.light())
            val german = QueueStyles.Default.resolve(conversationThemeIn("de"))

            listOf(english.pendingLabel, english.activeLabel, english.doneLabel) shouldBe
                listOf("Pending", "In progress", "Done")
            german.doneLabel shouldBe "Erledigt"
        }
    }

    context("section") {
        test("shows its title and count and hides its items when its header is pressed") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Queue {
                            QueueSection(title = SECTION, count = THREE) { QueueItem(text = FIRST) }
                        }
                    }
                }

                onNodeWithText("3").assertExists()
                onNodeWithText(FIRST).assertExists()
                onNodeWithText(SECTION).performClick()
                waitForIdle()
                onNodeWithText(FIRST).assertDoesNotExist()
            }
        }

        test("starts collapsed when asked to, also from right to left") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            QueueSection(title = SECTION, count = 1, initiallyExpanded = false) {
                                QueueItem(text = FIRST)
                            }
                        }
                    }
                }

                onNodeWithText(FIRST).assertDoesNotExist()
                onNodeWithText(SECTION).performClick()
                waitForIdle()
                onNodeWithText(FIRST).assertExists()
            }
        }
    }

    context("item") {
        test("says its state and shows its description and attachments") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Queue {
                            QueueItem(text = FIRST, state = QueueItemState.Active, description = "Started 10:02")
                            QueueItem(text = SECOND, state = QueueItemState.Done, attachments = { Text("keys.csv") })
                            QueueItem(text = "Archive the logs")
                        }
                    }
                }

                onNodeWithText(FIRST).assert(stated("In progress"))
                onNodeWithText(SECOND).assert(stated("Done"))
                onNodeWithText("Archive the logs").assert(stated("Pending"))
                onNodeWithText("Started 10:02").assertExists()
                onNodeWithText("keys.csv").assertExists()
            }
        }

        test("runs an action and fills itself while the pointer is on it") {
            val removed = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        val style = queueStyle().copy(itemHover = Color.Red)
                        QueueItem(text = FIRST, modifier = Modifier.testTag(TAG), style = style) {
                            QueueItemAction(onClick = count, icon = Lucide.X, label = REMOVE, style = style)
                        }
                    }
                }

                onNodeWithTag(TAG).performMouseInput { moveTo(center) }
                waitForIdle()
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[EDGE, pixels.height / 2] shouldBe Color.Red
                onNodeWithContentDescription(REMOVE).performClick()
            }

            removed shouldBe 1
        }

        test("reveals its actions to the first touch and runs one with the next") {
            val removed = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        QueueItem(text = FIRST, modifier = Modifier.testTag(TAG)) {
                            QueueItemAction(onClick = count, icon = Lucide.X, label = REMOVE)
                        }
                    }
                }

                val action = onNodeWithContentDescription(REMOVE)
                action.performTouchInput { click() }
                waitForIdle()
                action.performTouchInput { click() }
            }

            removed shouldBe 1
        }

        test("shows a changed style of the queue") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = queueStyle().copy(container = Color.Blue, doneLabel = "Finished")
                        Queue(modifier = Modifier.testTag(TAG), style = style) {
                            QueueItem(text = FIRST, state = QueueItemState.Done, style = style)
                        }
                    }
                }

                onNodeWithText(FIRST).assert(stated("Finished"))
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[EDGE, pixels.height / 2] shouldBe Color.Blue
            }
        }
    }
})
