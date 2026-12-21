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

package com.davils.kiro.ui.ai.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val TITLE: String = "Move the cache to Redis"
private const val FIRST: String = "Add the client"
private const val SECOND: String = "Replace the map"
private val outline: PlanOutline = PlanOutline(
    title = TITLE,
    steps = listOf(FIRST, SECOND),
    description = "Two steps, no downtime",
)

private fun darkestOf(map: PixelMap): Float {
    val colors = (0 until map.width).flatMap { x -> (0 until map.height).map { y -> map[x, y] } }
    return colors.filter { color -> color.alpha == 1f }.minOf { color -> color.red }
}

@OptIn(ExperimentalTestApi::class)
class PlanTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their card from the surfaces and the spacing and their shimmer from the motion of the theme") {
            val style = PlanStyles.Default.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.padding shouldBe light.spacing(steps = 4f)
            style.stepGap shouldBe light.spacing(steps = 2f)
            style.indent shouldBe light.sizes.sm.icon + light.sizes.sm.gap
            style.disclosure.headerColor shouldBe light.colors.content.strong
            style.shimmerColor shouldBe light.colors.content.subtle
            style.isShimmering shouldBe true
            PlanStyles.Default.resolve(reducedMotion).isShimmering shouldBe false
        }

        test("number the steps in the language of the theme") {
            PlanStyles.Default.resolve(light).stepNumber(2) shouldBe "2."
            PlanStyles.Default.resolve(reasoningTheme(tag = "ar")).stepNumber(2) shouldNotBe ""
        }
    }

    context("plan") {
        test("shows its numbered steps and its footer once the header opened them") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Plan(
                            plan = outline,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            footer = { Button(onClick = {}, modifier = Modifier.testTag(TAG)) { Text("Build") } },
                        )
                    }
                }

                onNodeWithText(FIRST).assertDoesNotExist()
                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNodeWithText("1.").assertExists()
                onNodeWithText(SECOND).assertExists()
                onNodeWithTag(TAG).assertExists()
            }

            isExpanded shouldBe true
        }

        test("shows a changed number and a plan without description or footer") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Plan(
                            plan = outline.copy(description = ""),
                            expanded = true,
                            onExpandedChange = {},
                            style = planStyle().copy(stepNumber = { number -> "Step $number" }),
                        )
                    }
                }

                onNodeWithText("Step 2").assertExists()
            }
        }

        test("turns the color of its title while it streams") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = light) {
                        Plan(plan = outline, expanded = false, onExpandedChange = {}, isStreaming = true)
                    }
                }

                mainClock.advanceTimeByFrame()
                val title = onNodeWithText(TITLE, useUnmergedTree = true)
                val before = darkestOf(title.captureToImage().toPixelMap())
                val period = PlanStyles.Default.resolve(light).shimmerPeriod
                mainClock.advanceTimeBy(period.inWholeMilliseconds)
                val after = darkestOf(title.captureToImage().toPixelMap())

                after shouldNotBe before
            }
        }
    }
})
