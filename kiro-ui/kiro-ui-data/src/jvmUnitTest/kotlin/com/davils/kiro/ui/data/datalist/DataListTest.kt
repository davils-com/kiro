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

package com.davils.kiro.ui.data.datalist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.fixture.TAG
import com.davils.kiro.ui.data.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LABEL: String = "label"
private const val VALUE: String = "value"
private const val LINE_ROW: Int = 22
private const val LINE_COLUMN: Int = 100
private const val GAP_ROW: Int = 16

@OptIn(ExperimentalTestApi::class)
class DataListTest : FunSpec({
    val light = Theme.light()
    val style = DataListStyles.Default.resolve(light)

    context("styles") {
        test("derive the texts, the colors and the spaces from the tokens") {
            style.labelStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.valueStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.labelColor shouldBe light.colors.content.subtle
            style.valueColor shouldBe light.colors.content.strong
            style.labelWidth shouldBe light.spacing(steps = 24f)
            style.columnGap shouldBe light.spacing(steps = 4f)
            style.labelGap shouldBe light.spacing(steps = 1f)
            style.rowGap shouldBe light.spacing(steps = 3f)
            style.alignment shouldBe Alignment.Top
            style.divider.width shouldBe 0.dp
        }
    }

    context("data list") {
        test("sets the values of a horizontal list in one column beside the labels") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DataList(modifier = Modifier.width(400.dp)) {
                            item(label = "Order", value = "A-1042")
                            item(label = "Shipping address", value = "Hafenstraße 12, Hamburg")
                        }
                    }
                }

                val first = onNodeWithText("A-1042").getUnclippedBoundsInRoot()
                val second = onNodeWithText("Hafenstraße 12, Hamburg").getUnclippedBoundsInRoot()
                val label = onNodeWithText("Shipping address").getUnclippedBoundsInRoot()
                first.left shouldBe second.left
                first.left shouldBe label.right + 16.dp
                second.top shouldBe first.bottom + 12.dp
                onNodeWithText("Order").assertLeftPositionInRootIsEqualTo(0.dp)
            }
        }

        test("keeps the labels within their share of the width and at their least width") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DataList(
                            modifier = Modifier.width(200.dp),
                            style = dataListStyle().copy(labelFraction = 0.25f, columnGap = 10.dp),
                        ) {
                            item(label = { Box(Modifier.size(width = 120.dp, height = 10.dp).testTag(LABEL)) }) {
                                Box(Modifier.size(width = 300.dp, height = 20.dp).testTag(VALUE))
                            }
                        }
                        DataList(modifier = Modifier.testTag(TAG)) {
                            item(label = { Box(Modifier.size(10.dp)) }, value = { Box(Modifier.size(30.dp)) })
                        }
                    }
                }

                onNodeWithTag(LABEL).assertWidthIsEqualTo(50.dp)
                onNodeWithTag(VALUE).assertWidthIsEqualTo(140.dp)
                onNodeWithTag(VALUE).assertLeftPositionInRootIsEqualTo(60.dp)
                onNodeWithTag(TAG).assertWidthIsEqualTo(142.dp)
                onNodeWithTag(TAG).assertHeightIsEqualTo(30.dp)
            }
        }

        test("sets the value of a vertical list below its label") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DataList(modifier = Modifier.testTag(TAG), orientation = Orientation.Vertical) {
                            item(label = { Box(Modifier.size(width = 40.dp, height = 10.dp)) }) {
                                Box(Modifier.size(width = 70.dp, height = 20.dp).testTag(VALUE))
                            }
                            item(label = { Box(Modifier.size(width = 90.dp, height = 10.dp).testTag(LABEL)) }) {
                                Box(Modifier.size(width = 20.dp, height = 20.dp))
                            }
                        }
                    }
                }

                onNodeWithTag(VALUE).assertTopPositionInRootIsEqualTo(14.dp)
                onNodeWithTag(VALUE).assertLeftPositionInRootIsEqualTo(0.dp)
                onNodeWithTag(LABEL).assertTopPositionInRootIsEqualTo(46.dp)
                onNodeWithTag(TAG).assertWidthIsEqualTo(90.dp)
                onNodeWithTag(TAG).assertHeightIsEqualTo(80.dp)
            }
        }

        test("draws a changed style: a line between the pairs and values in the middle of their row") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = dataListStyle().copy(
                            divider = Border(width = 4.dp, color = Color.Red),
                            rowGap = 20.dp,
                            alignment = Alignment.CenterVertically,
                        )
                        DataList(modifier = Modifier.width(200.dp).testTag(TAG), style = changed) {
                            item(label = { Box(Modifier.size(10.dp).testTag(LABEL)) }) {
                                Box(Modifier.size(width = 20.dp, height = 10.dp))
                            }
                            item(label = { Box(Modifier.size(10.dp)) }, value = { Box(Modifier.size(30.dp)) })
                            item(label = { Box(Modifier.size(10.dp)) }) {
                                Box(Modifier.size(30.dp).background(Color.Blue).testTag(VALUE))
                            }
                        }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(118.dp)
                onNodeWithTag(VALUE).assertTopPositionInRootIsEqualTo(88.dp)
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[LINE_COLUMN, LINE_ROW] shouldBe Color.Red
                pixels[LINE_COLUMN, GAP_ROW].alpha shouldBe 0f
            }
        }

        test("is empty without pairs") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DataList(modifier = Modifier.testTag(TAG)) {}
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(0.dp)
            }
        }
    }
})
