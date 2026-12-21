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

package com.davils.kiro.ui.ai.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.components.empty.EmptyStyles
import com.davils.kiro.ui.components.messagescroller.MessageScrollerStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquare
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MESSAGE: String = "The backup finished at 02:14."
private const val COMPOSER: String = "composer"
private const val WIDE: Int = 600
private const val TALL: Int = 400
private const val NARROW: Int = 200
private const val EDGE: Int = 2

@OptIn(ExperimentalTestApi::class)
class ChatTest : FunSpec({
    context("styles") {
        test("take the canvas, the spacing of the theme and the scroller and empty state of the theme") {
            val theme = Theme.light()
            val style = ChatStyles.Default.resolve(theme)

            style.container shouldBe theme.colors.surface.canvas
            style.padding shouldBe theme.sizes.md.gap
            style.contentMaxWidth shouldBe theme.spacing(steps = 180f)
            style.scroller shouldBe MessageScrollerStyles.Default.resolve(theme)
            style.empty shouldBe EmptyStyles.Default.resolve(theme).copy(border = null)
            style.emptyIcon shouldBe Lucide.MessageSquare
        }

        test("speak English without a language and German in German") {
            val english = ChatStyles.Default.resolve(Theme.light())
            val german = ChatStyles.Default.resolve(conversationThemeIn("de"))

            english.emptyTitle shouldBe "Start a conversation"
            english.emptyDescription shouldBe "Ask a question or describe a task to begin."
            german.emptyTitle shouldBe "Unterhaltung beginnen"
        }
    }

    context("layout") {
        test("shows an invitation in place of the messages while it is empty") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = Modifier.size(width = WIDE.dp, height = TALL.dp)) {
                            Chat(isEmpty = true) { Text(MESSAGE) }
                        }
                    }
                }

                onNodeWithText("Start a conversation").assertExists()
                onNodeWithText("Ask a question or describe a task to begin.").assertExists()
                onNodeWithText(MESSAGE).assertDoesNotExist()
            }
        }

        test("shows its header, messages and composer and keeps them within the greatest width") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = chatStyle().copy(contentMaxWidth = NARROW.dp)
                        Box(modifier = Modifier.size(width = WIDE.dp, height = TALL.dp)) {
                            Chat(
                                style = style,
                                header = { Text("Incident 4711") },
                                composer = { Box(modifier = Modifier.fillMaxWidth().testTag(COMPOSER)) },
                            ) { Text(MESSAGE) }
                        }
                    }
                }

                onNodeWithText("Incident 4711").assertExists()
                onNodeWithText(MESSAGE).assertExists()
                onNodeWithTag(COMPOSER).assertWidthIsEqualTo(NARROW.dp)
            }
        }

        test("shows a changed empty state and the fill of its style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = Modifier.size(width = WIDE.dp, height = TALL.dp).testTag(TAG)) {
                            Chat(
                                isEmpty = true,
                                style = chatStyle().copy(container = Color.Blue),
                                empty = { Text("Nothing here yet") },
                            ) { Text(MESSAGE) }
                        }
                    }
                }

                onNodeWithText("Nothing here yet").assertExists()
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[EDGE, EDGE] shouldBe Color.Blue
            }
        }
    }
})
