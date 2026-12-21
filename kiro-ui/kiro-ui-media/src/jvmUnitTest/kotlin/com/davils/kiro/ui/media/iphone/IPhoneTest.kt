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

package com.davils.kiro.ui.media.iphone

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.device.PhoneEdge
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.picture
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val SCREEN: String = "screen"
private const val BODY_X: Int = 8
private const val ISLAND_Y: Int = 29
private const val BUTTON_Y: Int = 180
private const val SCREEN_LEFT: Float = 12.85f
private const val SCREEN_WIDTH: Float = 254.3f
private const val BUTTONS: Int = 4

private fun colored(style: IPhoneStyle): IPhoneStyle = style.copy(
    bodyColor = Color.Red,
    bodyBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    screenColor = Color.Green,
    screenBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    islandColor = Color.Blue,
    buttonColor = Color.Yellow,
)

@OptIn(ExperimentalTestApi::class)
class IPhoneTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its colors and its width from the tokens of the theme") {
        val style = IPhoneStyles.Default.resolve(light)

        style.width shouldBe 280.dp
        style.bodyColor shouldBe light.colors.surface.sunken
        style.bodyBorder shouldBe Border(width = light.borders.thin, color = light.colors.stroke.strong)
        style.screenColor shouldBe light.colors.surface.canvas
        style.islandColor shouldBe light.colors.stroke.strong
        style.buttons.size shouldBe BUTTONS
        style.buttons.count { button -> button.edge == PhoneEdge.Left } shouldBe BUTTONS - 1
    }

    test("keeps its proportions and puts the content on the screen") {
        runComposeUiTest {
            setContent {
                Themed {
                    IPhone(modifier = Modifier.testTag(TAG)) { Box(Modifier.fillMaxSize().testTag(SCREEN)) }
                }
            }

            onNodeWithTag(TAG).assertWidthIsEqualTo(280.dp)
            onNodeWithTag(TAG).assertHeightIsEqualTo(560.dp)
            val screen = onNodeWithTag(SCREEN).getUnclippedBoundsInRoot()
            screen.left.value shouldBe (SCREEN_LEFT plusOrMinus 1f)
            screen.width.value shouldBe (SCREEN_WIDTH plusOrMinus 1f)
        }
    }

    test("shows a changed style and follows a width of the modifier") {
        runComposeUiTest {
            setContent {
                Themed {
                    IPhone(modifier = Modifier.width(280.dp).testTag(TAG), style = colored(iPhoneStyle())) {}
                }
            }

            val node = onNodeWithTag(TAG)
            val pixels = node.captureToImage().toPixelMap()
            pixels[BODY_X, pixels.height / 2] shouldBe Color.Red
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Green
            pixels[pixels.width / 2, ISLAND_Y] shouldBe Color.Blue
            pixels[1, BUTTON_Y] shouldBe Color.Yellow
        }
    }

    test("shows a picture on the screen and names it") {
        runComposeUiTest {
            setContent {
                Themed {
                    IPhone(
                        painter = picture(Color.Magenta),
                        contentDescription = "Inbox",
                        modifier = Modifier.width(140.dp).testTag(TAG),
                    )
                }
            }

            onNodeWithContentDescription("Inbox").assertExists()
            onNodeWithTag(TAG).assertHeightIsEqualTo(280.dp)
            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Magenta
        }
    }
})
