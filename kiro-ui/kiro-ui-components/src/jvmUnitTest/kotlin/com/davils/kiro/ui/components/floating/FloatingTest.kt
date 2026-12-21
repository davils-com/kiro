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

package com.davils.kiro.ui.components.floating

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PIN: String = "pin"

@OptIn(ExperimentalTestApi::class)
class FloatingTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("put the element half outside, without an offset") {
            val style = FloatingStyles.Default.resolve(light)

            style.outside.shouldBe(expected = 0.5f)
            style.offsetX shouldBe 0.dp
            style.offsetY shouldBe 0.dp
        }
    }

    context("floating") {
        test("pins the element to the top end corner and keeps the size of the content") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = Modifier.padding(20.dp)) {
                            Floating(
                                floating = { Box(modifier = Modifier.size(10.dp).testTag(PIN)) },
                                modifier = Modifier.testTag(TAG),
                            ) { Box(modifier = Modifier.size(width = 40.dp, height = 30.dp)) }
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertWidthIsEqualTo(40.dp)
                node.assertHeightIsEqualTo(30.dp)
                val pin = onNodeWithTag(PIN).getUnclippedBoundsInRoot()
                pin.left shouldBe 55.dp
                pin.top shouldBe 15.dp
            }
        }

        test("follows the placement and the direction of the text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Box(modifier = Modifier.padding(20.dp)) {
                                Floating(
                                    floating = { Box(modifier = Modifier.size(10.dp).testTag(PIN)) },
                                    placement = FloatPlacement.BottomEnd,
                                ) { Box(modifier = Modifier.size(width = 40.dp, height = 30.dp).testTag(TAG)) }
                            }
                        }
                    }
                }

                val content = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val pin = onNodeWithTag(PIN).getUnclippedBoundsInRoot()
                pin.left shouldBe content.left - 5.dp
                pin.top shouldBe content.bottom - 5.dp
            }
        }

        test("places the element by a changed style: inside, with offsets") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = floatingStyle().copy(outside = 0f, offsetX = 4.dp, offsetY = 2.dp)
                        Floating(
                            floating = { Box(modifier = Modifier.size(10.dp).testTag(PIN)) },
                            placement = FloatPlacement.TopStart,
                            style = changed,
                        ) { Box(modifier = Modifier.size(40.dp)) }
                    }
                }

                val pin = onNodeWithTag(PIN).getUnclippedBoundsInRoot()
                pin.left shouldBe 4.dp
                pin.top shouldBe 2.dp
            }
        }
    }
})
