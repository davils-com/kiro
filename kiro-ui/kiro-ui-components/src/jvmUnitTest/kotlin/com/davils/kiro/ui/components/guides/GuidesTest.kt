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

package com.davils.kiro.ui.components.guides

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val INNER: String = "inner"
private const val ROW: Int = 20
private const val SECOND_LINE: Int = 40
private const val THIRD_LINE: Int = 60
private const val TRACK: Int = 20
private const val GUTTER_FROM: Int = 42
private const val GUTTER_UNTIL: Int = 58
private const val ROW_LINE: Int = 50
private const val COLUMNS: Int = 12

@Composable
private fun changed(gutter: GuideGutter, mark: GuideMark): GuidesStyle = guidesStyle().copy(
    columns = 2,
    rows = 0,
    columnGap = 20.dp,
    margin = 0.dp,
    lineColor = Color.Red,
    lineWidth = 2.dp,
    gutter = gutter,
    gutterColor = Color.Blue,
    gutterSpacing = 4.dp,
    gutterStroke = 2.dp,
    mark = mark,
    markColor = Color.Green,
    markSize = 8.dp,
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pixels(): PixelMap {
    val node = onNodeWithTag(TAG)
    return node.captureToImage().toPixelMap()
}

private fun PixelMap.blueIn(columns: IntRange): Int = columns.sumOf { x ->
    (0 until height).count { y -> this[x, y].blue > maxOf(a = this[x, y].red, b = this[x, y].green) }
}

@OptIn(ExperimentalTestApi::class)
class GuidesTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("draw twelve columns with hatched gutters in the stroke colors") {
            val style = GuidesStyles.Default.resolve(light)

            style.columns shouldBe COLUMNS
            style.rows shouldBe 0
            style.columnGap shouldBe 16.dp
            style.margin shouldBe 8.dp
            style.lineColor shouldBe light.colors.stroke.default
            style.lineWidth shouldBe light.borders.thin
            style.gutter shouldBe GuideGutter.Hatched
            style.mark shouldBe GuideMark.Plus
            style.markColor shouldBe light.colors.content.subtle
        }
    }

    context("guides") {
        test("draw the lines of a changed style over the content and leave the gutters empty") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Guides(
                            modifier = Modifier.testTag(TAG),
                            style = changed(gutter = GuideGutter.None, mark = GuideMark.None),
                        ) { Box(modifier = Modifier.size(width = 100.dp, height = 40.dp)) }
                    }
                }

                val pixels = pixels()
                pixels[SECOND_LINE, ROW] shouldBe Color.Red
                pixels[THIRD_LINE, ROW] shouldBe Color.Red
                pixels[TRACK, ROW].alpha shouldBe 0f
                pixels.blueIn(columns = GUTTER_FROM..GUTTER_UNTIL) shouldBe 0
            }
        }

        test("hatch or dot the gutters and mark the corners") {
            listOf(GuideGutter.Hatched, GuideGutter.Dotted).forEach { gutter ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            Guides(
                                modifier = Modifier.testTag(TAG),
                                style = changed(gutter = gutter, mark = GuideMark.Dot),
                            ) { Box(modifier = Modifier.size(width = 100.dp, height = 40.dp)) }
                        }
                    }

                    val pixels = pixels()
                    pixels.blueIn(columns = GUTTER_FROM..GUTTER_UNTIL) shouldBeGreaterThan 0
                    pixels.blueIn(columns = 1 until TRACK) shouldBe 0
                    pixels[1, 1] shouldBe Color.Green
                }
            }
        }

        test("draw the lines of rows and a plus or a square at the corners") {
            listOf(GuideMark.Plus, GuideMark.Square).forEach { mark ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            val style = changed(gutter = GuideGutter.None, mark = mark)
                            val rows = style.copy(
                                columns = 0,
                                rows = 2,
                                rowGap = 0.dp,
                                margin = 10.dp,
                                markStroke = 2.dp,
                            )
                            Guides(modifier = Modifier.testTag(TAG), style = rows) {
                                Box(modifier = Modifier.size(100.dp))
                            }
                        }
                    }

                    val pixels = pixels()
                    pixels[ROW_LINE, ROW_LINE] shouldBe Color.Red
                    val marked = (0 until ROW).count { x -> pixels[x, ROW / 2] == Color.Green }
                    marked shouldBeGreaterThan 0
                }
            }
        }

        test("say nothing and leave the content below them in use") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Guides(modifier = Modifier.testTag(TAG)) {
                            val inner = Modifier.size(100.dp).testTag(INNER)
                            Box(modifier = inner.clickable(role = Role.Button, onClick = count))
                        }
                    }
                }

                onNodeWithTag(TAG).assertHasNoClickAction()
                onNodeWithTag(INNER).performClick()
            }

            clicks shouldBe 1
        }
    }
})
