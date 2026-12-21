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

package com.davils.kiro.ui.media.safari

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PAGE: String = "page"
private const val URL: String = "davils.com/kiro"
private const val FIRST_BUTTON: Int = 16
private const val SECOND_BUTTON: Int = 36
private const val BAR_MIDDLE: Int = 20
private const val BUTTONS: Int = 3

@OptIn(ExperimentalTestApi::class)
class SafariTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its colors and its lengths from the tokens of the theme") {
        val style = SafariStyles.Default.resolve(light)

        style.container shouldBe light.colors.surface.canvas
        style.barContainer shouldBe light.colors.surface.sunken
        style.barHeight shouldBe light.sizes.lg.height
        style.buttonColors shouldBe List(size = BUTTONS) { light.colors.stroke.strong }
        style.buttonSize shouldBe 12.dp
        style.addressColor shouldBe light.colors.content.subtle
        style.selectedTabColor shouldBe light.colors.content.strong
        style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
    }

    test("shows the address and the content below the toolbar") {
        runComposeUiTest {
            setContent {
                Themed {
                    Safari(modifier = Modifier.width(400.dp), url = URL) {
                        Box(Modifier.fillMaxWidth().height(100.dp).testTag(PAGE))
                    }
                }
            }

            onNodeWithText(URL).assertExists()
            onNodeWithTag(PAGE).assertTopPositionInRootIsEqualTo(light.sizes.lg.height + light.borders.thin)
        }
    }

    test("shows the titles of the tabs between the toolbar and the content") {
        runComposeUiTest {
            setContent {
                Themed {
                    Safari(modifier = Modifier.width(400.dp), tabs = listOf("Overview", "Pricing"), selectedTab = 1) {
                        Box(Modifier.fillMaxWidth().height(100.dp).testTag(PAGE))
                    }
                }
            }

            val strip = light.sizes.xs.height + 4.dp
            onNodeWithText("Overview").assertExists()
            onNodeWithText("Pricing").assertExists()
            onNodeWithTag(PAGE).assertTopPositionInRootIsEqualTo(light.sizes.lg.height + strip + light.borders.thin)
        }
    }

    test("shows a changed style") {
        runComposeUiTest {
            setContent {
                Themed {
                    val changed = safariStyle().copy(
                        shape = RectangleShape,
                        border = Border(width = Dp.Hairline, color = Color.Transparent),
                        barContainer = Color.Red,
                        barHeight = 40.dp,
                        barPadding = 10.dp,
                        buttonSize = 12.dp,
                        buttonGap = 8.dp,
                        buttonColors = listOf(Color.Blue, Color.Green),
                        container = Color.Yellow,
                    )
                    Safari(modifier = Modifier.width(300.dp).testTag(TAG), style = changed) {
                        Box(Modifier.fillMaxWidth().height(59.dp))
                    }
                }
            }

            val node = onNodeWithTag(TAG)
            node.assertHeightIsEqualTo(100.dp)
            val pixels = node.captureToImage().toPixelMap()
            pixels[2, 2] shouldBe Color.Red
            pixels[FIRST_BUTTON, BAR_MIDDLE] shouldBe Color.Blue
            pixels[SECOND_BUTTON, BAR_MIDDLE] shouldBe Color.Green
            pixels[pixels.width / 2, pixels.height - 2] shouldBe Color.Yellow
        }
    }
})
