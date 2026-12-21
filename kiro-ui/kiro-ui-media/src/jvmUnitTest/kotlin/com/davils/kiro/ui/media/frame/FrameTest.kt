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

package com.davils.kiro.ui.media.frame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.Unknown
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PANEL: String = "panel"
private const val SECOND: String = "second"
private const val ACTION: String = "action"
private const val TITLE: String = "Quarterly report"
private const val INSIDE: Int = 10

@OptIn(ExperimentalTestApi::class)
class FrameTest : FunSpec({
    val light = Theme.light()
    val styles = FrameStyles.Default

    context("styles") {
        test("derive the frame from the tokens of the theme") {
            val style = styles.resolve(light, FrameVariant.Default)

            style.container shouldBe light.colors.surface.sunken
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe 6.dp
            style.gap shouldBe 6.dp
            style.panelContainer shouldBe light.colors.surface.raised
            style.panelPadding shouldBe 16.dp
            style.titleColor shouldBe light.colors.content.strong
            style.descriptionColor shouldBe light.colors.content.subtle
            style.footerColor shouldBe light.colors.content.subtle
        }

        test("join the parts of a stacked frame by hairlines") {
            val style = styles.resolve(light, FrameVariant.Stacked)

            style.container shouldBe light.colors.stroke.default
            style.padding shouldBe Dp.Hairline
            style.gap shouldBe light.borders.thin
            style.panelShape shouldBe RectangleShape
            style.headerContainer shouldBe light.colors.surface.sunken
        }

        test("refuse a variant without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("frame") {
        test("stacks a header, panels and a footer and names the title a heading") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Frame(modifier = Modifier.width(240.dp)) {
                            FrameHeader(title = TITLE, description = "Revenue by region")
                            FramePanel(modifier = Modifier.testTag(PANEL)) { Box(Modifier.size(40.dp)) }
                            FramePanel(modifier = Modifier.testTag(SECOND)) { Box(Modifier.size(40.dp)) }
                            FrameFooter { Text(text = "Updated today") }
                        }
                    }
                }

                onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
                onNodeWithText("Revenue by region").assertExists()
                onNodeWithText("Updated today").assertExists()
                onNodeWithTag(PANEL).assertHeightIsEqualTo(72.dp)
                onNodeWithTag(SECOND).assertTopPositionInRootIsEqualTo(152.dp)
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = frameStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 2.dp, color = Color.Blue),
                            padding = 20.dp,
                            panelContainer = Color.Green,
                            panelBorder = Border(width = Dp.Hairline, color = Color.Transparent),
                            panelShape = RectangleShape,
                        )
                        Frame(modifier = Modifier.width(100.dp).testTag(TAG), style = changed) {
                            FramePanel { Box(Modifier.size(20.dp)) }
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(92.dp)
                val pixels = node.captureToImage().toPixelMap()
                pixels[0, 0] shouldBe Color.Blue
                pixels[INSIDE, INSIDE] shouldBe Color.Red
                pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Green
            }
        }

        test("lets a picture fill a panel that is not padded") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Frame(modifier = Modifier.width(100.dp), variant = FrameVariant.Stacked) {
                            FramePanel(modifier = Modifier.testTag(PANEL), isPadded = false) {
                                Box(Modifier.fillMaxWidth().height(30.dp).background(Color.Red))
                            }
                        }
                    }
                }

                val node = onNodeWithTag(PANEL)
                node.assertHeightIsEqualTo(30.dp)
                val pixels = node.captureToImage().toPixelMap()
                pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Red
            }
        }

        test("replaces the action of the header through its slot") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Frame {
                            FrameHeader(title = TITLE, action = { Box(Modifier.size(10.dp).testTag(ACTION)) })
                        }
                    }
                }

                onNodeWithTag(ACTION).assertExists()
            }
        }
    }
})
