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

package com.davils.kiro.ui.components.collapsible

import androidx.compose.animation.EnterTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val PADDED: String = "padded"
private const val BESIDE: Int = 16
private const val CORNER: Int = 20

private const val DETAILS: String = "Details"

@OptIn(ExperimentalTestApi::class)
class CollapsibleTest : FunSpec({
    context("styles") {
        test("expand vertically unless motion is reduced") {
            CollapsibleStyles.Default.resolve(Theme.light()).enter shouldNotBe EnterTransition.None
            CollapsibleStyles.Default.resolve(reducedMotion).enter shouldBe EnterTransition.None
        }
    }

    context("trigger") {
        test("is a large enough target that its content padding makes larger") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Collapsible(expanded = false, onExpandedChange = {}) {
                            CollapsibleTrigger(modifier = Modifier.testTag(TAG)) { Text("Plain") }
                            CollapsibleTrigger(
                                modifier = Modifier.testTag(PADDED),
                                contentPadding = PaddingValues(vertical = 12.dp),
                            ) { Text("Padded") }
                        }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(reducedMotion.sizes.xs.height)
                onNodeWithTag(PADDED).assertHeightIsEqualTo(48.dp)
                findings() shouldBe emptyList()
            }
        }

        test("shows a rounded area past its content while the pointer is on it") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.testTag(TAG).padding(20.dp).width(200.dp)) {
                            Collapsible(expanded = false, onExpandedChange = {}) {
                                CollapsibleTrigger(modifier = Modifier.testTag(PADDED)) { Text(DETAILS) }
                            }
                        }
                    }
                }

                onNodeWithTag(PADDED).performMouseInput { moveTo(center) }
                waitForIdle()
                val pixels = pixelsOf(TAG)
                val middle = pixels.height / 2
                pixels[BESIDE, middle] shouldNotBe pixels[0, 0]
                pixels[BESIDE - 1, CORNER] shouldBe pixels[0, 0]
            }
        }

        test("turns its chevron with the state and leaves it to the content on request") {
            runComposeUiTest {
                var isExpanded by mutableStateOf(false)
                var isOwn by mutableStateOf(false)
                setContent {
                    Themed(theme = reducedMotion) {
                        Collapsible(expanded = isExpanded, onExpandedChange = {}) {
                            val own: @Composable () -> Unit = {}
                            CollapsibleTrigger(
                                modifier = Modifier.testTag(TAG),
                                indicator = own.takeIf { isOwn } ?: { CollapsibleChevron() },
                            ) {}
                        }
                    }
                }

                val shut = pixelsOf(TAG)
                isExpanded = true
                waitForIdle()
                val open = pixelsOf(TAG)
                val rows = 0 until shut.height
                val columns = 0 until shut.width

                fun inkOf(pixels: PixelMap, half: IntRange): Int = half.sumOf { y ->
                    columns.count { x -> pixels[x, y] != pixels[0, 0] }
                }

                val upper = rows.first..rows.last / 2
                inkOf(pixels = open, half = upper) shouldNotBe inkOf(pixels = shut, half = upper)
                isOwn = true
                waitForIdle()
                onNodeWithTag(TAG).assertWidthIsEqualTo(0.dp)
            }
        }
    }

    context("collapsible") {
        test("shows its content after the trigger was clicked") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var isExpanded by remember { mutableStateOf(false) }
                        Collapsible(expanded = isExpanded, onExpandedChange = { isExpanded = it }) {
                            CollapsibleTrigger(modifier = Modifier.testTag(TAG)) { Text("Toggle") }
                            CollapsibleContent { Text(DETAILS) }
                        }
                    }
                }

                onNodeWithText(DETAILS).assertDoesNotExist()
                onNodeWithTag(TAG).performClick()
                waitForIdle()
                onNodeWithText(DETAILS).assertExists()
                onNodeWithTag(TAG).performSemanticsAction(SemanticsActions.Collapse)
                onNodeWithTag(TAG).performSemanticsAction(SemanticsActions.Expand)
            }
        }

        test("ignores toggles when it is disabled") {
            val changes = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Collapsible(expanded = false, onExpandedChange = { count() }, enabled = false) {
                            CollapsibleTrigger(modifier = Modifier.testTag(TAG)) { Text("Toggle") }
                            toggle()
                        }
                    }
                }

                onNodeWithTag(TAG).performClick()
            }

            changes shouldBe 0
        }
    }
})
