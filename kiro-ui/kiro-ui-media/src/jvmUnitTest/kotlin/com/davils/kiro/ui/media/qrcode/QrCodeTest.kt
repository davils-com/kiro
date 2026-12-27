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

package com.davils.kiro.ui.media.qrcode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ADDRESS: String = "https://davils.com"
private const val LOGO: String = "logo"
private const val FINDER: Int = 40
private const val QUIET: Int = 20
private const val QUIET_ZONE: Int = 4
private const val CODE_WIDTH: Int = 200
private const val CENTER_EDGE: Int = 20

private const val EVEN_WIDTH: Int = 160
private const val SHORT: Int = 20
private const val MIDDLE: Int = 150
private const val LONG: Int = 400
private const val LONGEST: Int = 2_331
private const val LARGEST_WIDTH: Int = 185
private const val SMALL_WIDTH: Int = 100

private fun textOf(letters: Int): String = "a".repeat(letters)

@OptIn(ExperimentalTestApi::class)
private fun colorsOf(letters: Int, modifier: Modifier): Set<Color> {
    val colors = mutableSetOf<Color>()
    runComposeUiTest {
        setContent {
            Themed { QrCode(text = textOf(letters), modifier = modifier.testTag(TAG), style = flat(qrCodeStyle())) }
        }
        val image = onNodeWithTag(TAG).captureToImage()
        val pixels = image.toPixelMap()
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) colors += pixels[x, y]
        }
    }
    return colors
}

private fun flat(style: QrCodeStyle): QrCodeStyle = style.copy(
    shape = RectangleShape,
    border = Border(width = Dp.Hairline, color = Color.Transparent),
    container = Color.Yellow,
    moduleColor = Color.Blue,
)

@OptIn(ExperimentalTestApi::class)
class QrCodeTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its colors and lengths from the theme and names the text") {
        val style = QrCodeStyles.Default.resolve(light)

        style.size shouldBe 160.dp
        style.quietZone shouldBe QUIET_ZONE
        style.container shouldBe light.colors.surface.canvas
        style.moduleColor shouldBe light.colors.content.strong
        style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
        style.label(ADDRESS) shouldBe "QR code: https://davils.com"
    }

    test("draws dark modules on a light ground in the dark theme, and the other way round on request") {
        val dark = Theme.dark()
        val style = QrCodeStyles.Default.resolve(dark)
        val themed = QrCodeStyles.Themed.resolve(dark)

        style.container shouldBe dark.colors.content.strong
        style.moduleColor shouldBe dark.colors.surface.canvas
        style.centerContainer shouldBe style.container
        themed.container shouldBe dark.colors.surface.canvas
        themed.moduleColor shouldBe dark.colors.content.strong
    }

    test("is one picture named by its text") {
        runComposeUiTest {
            setContent { Themed { QrCode(text = ADDRESS, modifier = Modifier.testTag(TAG)) } }

            val node = onNodeWithTag(TAG)
            node.assertContentDescriptionEquals("QR code: https://davils.com")
            node.assert(SemanticsMatcher.expectValue(key = SemanticsProperties.Role, expectedValue = Role.Image))
            node.assertWidthIsEqualTo(160.dp)
        }
    }

    test("draws the modules inside the quiet zone in a changed style") {
        runComposeUiTest {
            setContent {
                Themed {
                    QrCode(text = "HELLO", modifier = Modifier.size(200.dp).testTag(TAG), style = flat(qrCodeStyle()))
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels.width shouldBe CODE_WIDTH
            pixels[FINDER, FINDER] shouldBe Color.Blue
            pixels[QUIET, QUIET] shouldBe Color.Yellow
        }
    }

    test("draws every module on whole pixels, whether the width is even or odd") {
        listOf(EVEN_WIDTH, EVEN_WIDTH + 1).forEach { width ->
            listOf(SHORT, MIDDLE, LONG).forEach { letters ->
                val colors = colorsOf(letters = letters, modifier = Modifier.size(width.dp))
                colors shouldBe setOf(Color.Yellow, Color.Blue)
            }
        }
    }

    test("grows when its text needs more modules than the size of the style has pixels") {
        runComposeUiTest {
            setContent {
                Themed {
                    val text = textOf(LONGEST)
                    QrCode(text = text, modifier = Modifier.testTag(TAG), style = flat(qrCodeStyle()))
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels.width shouldBe LARGEST_WIDTH
            pixels[QUIET_ZONE, QUIET_ZONE] shouldBe Color.Blue
            pixels[QUIET_ZONE - 1, QUIET_ZONE - 1] shouldBe Color.Yellow
        }
    }

    test("stays within a place that is too small for it") {
        runComposeUiTest {
            setContent {
                Themed {
                    Box(Modifier.size(CODE_WIDTH.dp).background(Color.Red).testTag(TAG)) {
                        val text = textOf(LONGEST)
                        QrCode(text = text, modifier = Modifier.size(SMALL_WIDTH.dp), style = flat(qrCodeStyle()))
                    }
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            val beside = (0 until CODE_WIDTH).map { y -> pixels[SMALL_WIDTH + 1, y] }
            beside.toSet() shouldBe setOf(Color.Red)
        }
    }

    test("draws round modules with a radius and keeps their middle") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = flat(qrCodeStyle()).copy(moduleRadius = 0.5f)
                    QrCode(text = "HELLO", modifier = Modifier.size(200.dp).testTag(TAG), style = style)
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[FINDER, FINDER] shouldBe Color.Blue
        }
    }

    test("shows the center slot over the modules") {
        runComposeUiTest {
            setContent {
                Themed {
                    QrCode(
                        text = ADDRESS,
                        modifier = Modifier.size(200.dp).testTag(TAG),
                        errorCorrection = QrErrorCorrection.High,
                        style = flat(qrCodeStyle()).copy(centerContainer = Color.Green),
                    ) { Box(Modifier.fillMaxSize().background(Color.Red).testTag(LOGO)) }
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Red
            pixels[pixels.width / 2, pixels.height / 2 - CENTER_EDGE] shouldBe Color.Green
        }
    }
})
