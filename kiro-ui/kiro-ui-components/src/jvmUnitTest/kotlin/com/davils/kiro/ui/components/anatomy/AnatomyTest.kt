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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val TOP: String = "top"
private const val BOTTOM: String = "bottom"
private const val LABEL: String = "Label"
private const val PART: Int = 20
private const val ANCHOR_X: Int = 20
private const val ANCHOR_Y: Int = 10
private const val LANE_FROM: Int = 44
private const val LANE_UNTIL: Int = 80
private const val ROWS: Int = 100

private val parts: List<AnatomyPart> = listOf(
    AnatomyPart(key = TOP, label = "Leading icon"),
    AnatomyPart(key = BOTTOM, label = LABEL),
    AnatomyPart(key = "missing", label = "Not marked"),
)

@Composable
private fun Diagram(variant: AnatomyVariant) {
    val changed = anatomyStyle(variant).copy(
        gap = 40.dp,
        anchorColor = Color.Red,
        anchorSize = 6.dp,
        lineColor = Color.Blue,
        lineWidth = 2.dp,
    )
    Anatomy(parts = parts, modifier = Modifier.testTag(TAG), variant = variant, style = changed) {
        Box(modifier = Modifier.size(width = 40.dp, height = 100.dp)) {
            Box(modifier = Modifier.size(PART.dp).anatomyPart(key = TOP, anchor = Alignment.CenterEnd))
            Box(modifier = Modifier.size(PART.dp).align(Alignment.BottomStart).anatomyPart(BOTTOM))
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pixels(): PixelMap {
    waitForIdle()
    val node = onNodeWithTag(TAG)
    return node.captureToImage().toPixelMap()
}

private fun PixelMap.blueIn(columns: IntRange): Int =
    columns.sumOf { x -> (0 until ROWS).count { y -> this[x, y] == Color.Blue } }

@OptIn(ExperimentalTestApi::class)
class AnatomyTest : FunSpec({
    val light = Theme.light()
    val styles = AnatomyStyles.Default

    context("styles") {
        test("draw numbered markers in the accent color and hairlines in the strong stroke color") {
            val style = styles.resolve(light, AnatomyVariant.Elbow)

            style.gap shouldBe 48.dp
            style.markerSize shouldBe 20.dp
            style.markerColor shouldBe light.colors.accent.solid
            style.markerContentColor shouldBe light.colors.accent.onSolid
            style.labelColor shouldBe light.colors.content.default
            style.lineColor shouldBe light.colors.stroke.strong
            style.lineWidth shouldBe light.borders.thin
            style.anchorColor shouldBe light.colors.accent.solid
            style.isElbowed shouldBe true
            style.number(2) shouldBe "2"
        }

        test("draw straight lines for the straight variant") {
            styles.resolve(light, AnatomyVariant.Straight).isElbowed shouldBe false
        }

        test("refuse a variant without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("anatomy") {
        test("names its parts with numbered labels of real text beside the content") {
            runComposeUiTest {
                setContent { Themed { Diagram(variant = AnatomyVariant.Elbow) } }

                onNodeWithText("Leading icon").assertExists()
                onNodeWithText(LABEL).assertExists()
                onNodeWithText("Not marked").assertExists()
                onNodeWithText("1").assertExists()
                onNodeWithText("3").assertExists()
                onNodeWithTag(TAG).assertHasNoClickAction()
                (onNodeWithText(LABEL).getUnclippedBoundsInRoot().left > 80.dp) shouldBe true
            }
        }

        test("marks a part with a dot at its anchor and leads a line to its label, as a changed style says") {
            listOf(AnatomyVariant.Elbow, AnatomyVariant.Straight).forEach { variant ->
                runComposeUiTest {
                    setContent { Themed { Diagram(variant = variant) } }

                    val pixels = pixels()
                    pixels[ANCHOR_X, ANCHOR_Y] shouldBe Color.Red
                    pixels[ANCHOR_Y, ROWS - ANCHOR_Y] shouldBe Color.Red
                    pixels.blueIn(columns = LANE_FROM..LANE_UNTIL) shouldBeGreaterThan 0
                }
            }
        }

        test("leaves an element alone that is marked outside of an anatomy") {
            runComposeUiTest {
                setContent { Themed { Box(modifier = Modifier.size(PART.dp).testTag(TAG).anatomyPart(TOP)) } }

                onNodeWithTag(TAG).assertExists()
            }
        }
    }
})
