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

package com.davils.kiro.ui.media.android

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.BatteryFull
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.picture
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val SCREEN: String = "screen"
private const val BAR: String = "bar"
private const val BODY_X: Int = 6
private const val CAMERA_Y: Int = 24
private const val BUTTON_X: Int = 278
private const val BUTTON_Y: Int = 150
private const val BELOW_BAR: Float = 44.2f
private const val BELOW_SLOT: Float = 28.2f
private const val TOP: Float = 8.2f
private const val ICONS: Int = 3

private fun colored(style: AndroidStyle): AndroidStyle = style.copy(
    bodyColor = Color.Red,
    bodyBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    screenColor = Color.Green,
    screenBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    cameraColor = Color.Blue,
    buttonColor = Color.Yellow,
)

@OptIn(ExperimentalTestApi::class)
class AndroidTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its colors and its lengths from the tokens of the theme") {
        val style = AndroidStyles.Default.resolve(light)

        style.width shouldBe 280.dp
        style.bodyColor shouldBe light.colors.surface.sunken
        style.cameraColor shouldBe light.colors.stroke.strong
        style.statusBarHeight shouldBe 36.dp
        style.statusBarColor shouldBe light.colors.content.default
        style.statusIcons.size shouldBe ICONS
        style.statusIcons.last() shouldBe Lucide.BatteryFull
    }

    test("puts the content below the status bar and shows the time") {
        runComposeUiTest {
            setContent {
                Themed {
                    Android(statusBar = { AndroidStatusBar(time = "09:30") }) {
                        Box(Modifier.fillMaxSize().testTag(SCREEN))
                    }
                }
            }

            onNodeWithText("09:30").assertExists()
            onNodeWithTag(SCREEN).getUnclippedBoundsInRoot().top.value shouldBe (BELOW_BAR plusOrMinus 1f)
        }
    }

    test("replaces the status bar through its slot") {
        runComposeUiTest {
            setContent {
                Themed {
                    Android(statusBar = { Box(Modifier.fillMaxWidth().height(20.dp).testTag(BAR)) }) {
                        Box(Modifier.fillMaxSize().testTag(SCREEN))
                    }
                }
            }

            onNodeWithTag(BAR).getUnclippedBoundsInRoot().top.value shouldBe (TOP plusOrMinus 1f)
            onNodeWithTag(SCREEN).getUnclippedBoundsInRoot().top.value shouldBe (BELOW_SLOT plusOrMinus 1f)
        }
    }

    test("shows a changed style") {
        runComposeUiTest {
            setContent {
                Themed { Android(modifier = Modifier.testTag(TAG), style = colored(androidStyle()), statusBar = {}) {} }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[BODY_X, pixels.height / 2] shouldBe Color.Red
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Green
            pixels[pixels.width / 2, CAMERA_Y] shouldBe Color.Blue
            pixels[BUTTON_X, BUTTON_Y] shouldBe Color.Yellow
        }
    }

    test("lets a picture fill the whole screen and names it") {
        runComposeUiTest {
            setContent {
                Themed {
                    Android(
                        painter = picture(Color.Magenta),
                        contentDescription = "Dashboard",
                        modifier = Modifier.width(141.dp).testTag(TAG),
                    )
                }
            }

            onNodeWithContentDescription("Dashboard").assertExists()
            onNodeWithTag(TAG).assertHeightIsEqualTo(300.dp)
            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Magenta
        }
    }
})
