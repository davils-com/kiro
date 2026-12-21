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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.SizedPainter
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.picture
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HARBOUR: String = "The harbour at dawn"
private const val WIDE: Float = 10f

private fun SemanticsNodeInteractionsProvider.thumbnail(): SemanticsNodeInteraction =
    onAllNodesWithContentDescription(HARBOUR).onFirst()

private fun SemanticsNodeInteractionsProvider.enlarged(): SemanticsNodeInteraction =
    onAllNodesWithContentDescription(HARBOUR).onLast()

private val pane: SemanticsMatcher = SemanticsMatcher.expectValue(
    key = SemanticsProperties.PaneTitle,
    expectedValue = "Enlarged picture",
)

@OptIn(ExperimentalTestApi::class)
class ImageZoomTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its lengths, colors, motion and texts from the theme") {
        val style = ImageZoomStyles.Default.resolve(light)

        style.margin shouldBe 32.dp
        style.scrim shouldBe light.colors.scrim
        style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
        style.enlargeLabel shouldBe "Enlarge"
        style.closeLabel shouldBe "Close"
        style.title shouldBe "Enlarged picture"
    }

    test("opens enlarged in a modal pane on a click and closes on a click of the enlarged picture") {
        runComposeUiTest {
            setContent {
                Themed { ImageZoom(painter = picture(), contentDescription = HARBOUR, modifier = Modifier.size(80.dp)) }
            }

            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(1)
            thumbnail().performClick()
            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(2)
            onNode(pane).assertExists()
            enlarged().performClick()
            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(1)
        }
    }

    test("opens with the keyboard and closes with escape") {
        runComposeUiTest {
            setContent {
                Themed { ImageZoom(painter = picture(), contentDescription = HARBOUR, modifier = Modifier.size(80.dp)) }
            }

            val picture = thumbnail()
            picture.requestFocus()
            picture.performKeyInput { pressKey(Key.Enter) }
            val enlarged = enlarged()
            enlarged.requestFocus()
            enlarged.performKeyInput { pressKey(Key.Escape) }
            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(1)
        }
    }

    test("closes on a click beside the picture and on a scroll") {
        runComposeUiTest {
            setContent {
                Themed { ImageZoom(painter = picture(), contentDescription = HARBOUR, modifier = Modifier.size(80.dp)) }
            }

            thumbnail().performClick()
            onNode(pane).performTouchInput { click(topLeft) }
            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(1)
            thumbnail().performClick()
            onNode(pane).performMouseInput { scroll(delta = 1f) }
            onAllNodesWithContentDescription(HARBOUR).assertCountEquals(1)
        }
    }

    test("fits the enlarged picture into the window inside the margin of the style") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = imageZoomStyle().copy(margin = 0.dp)
                    val wide = SizedPainter(color = Color.Red, intrinsicSize = Size(width = WIDE, height = 1f))
                    ImageZoom(
                        painter = wide,
                        contentDescription = HARBOUR,
                        modifier = Modifier.size(40.dp),
                        style = style,
                    )
                }
            }

            thumbnail().performClick()
            enlarged().assertLeftPositionInRootIsEqualTo(0.dp)
        }
    }

    test("shows a changed border around the picture in its place") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = imageZoomStyle().copy(border = Border(width = 4.dp, color = Color.Blue))
                    ImageZoom(
                        painter = picture(Color.Red),
                        contentDescription = HARBOUR,
                        modifier = Modifier.size(80.dp).testTag(TAG),
                        style = style,
                    )
                }
            }

            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, 1] shouldBe Color.Blue
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Red
        }
    }
})
