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

package com.davils.kiro.ui.components.steps

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ACCOUNT: String = "Account"
private const val PLAN: String = "Plan"
private const val PAYMENT: String = "Payment"
private const val REVIEW: String = "Review"
private const val DOT: String = "dot"
private const val COUNT: Int = 4
private const val SECOND: String = "2"
private const val PLAN_FORM: String = "Plan form"

@Composable
private fun Checkout(
    log: (Int) -> Unit,
    isLinear: Boolean = false,
    orientation: Orientation = Orientation.Horizontal,
) {
    var current by remember { mutableIntStateOf(1) }
    Steps(
        current = current,
        onCurrentChange = { next ->
            current = next
            log(next)
        },
        orientation = orientation,
        isLinear = isLinear,
    ) {
        step(title = ACCOUNT, description = "Who you are") { Text(text = "Account form") }
        step(title = PLAN) { Text(text = PLAN_FORM) }
        step(title = PAYMENT, enabled = false) { Text(text = "Payment form") }
        step(title = REVIEW) { Text(text = "Review form") }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.stateOf(title: String): String? {
    val node = onNodeWithText(title).fetchSemanticsNode()
    return node.config.getOrNull(SemanticsProperties.StateDescription)
}

@OptIn(ExperimentalTestApi::class)
class StepsTest : FunSpec({
    val light = Theme.light()
    val styles = StepsStyles.Default

    context("styles") {
        test("take the sizes, the colors and the icon from the theme") {
            val style = styles.resolve(light, StepsSize.Default)
            val small = styles.resolve(light, StepsSize.Sm)

            style.indicatorSize shouldBe light.sizes.sm.height
            small.indicatorSize shouldBe light.sizes.xs.height
            style.indicatorShape shouldBe CircleShape
            style.indicatorBorder shouldBe light.borders.thin
            style.completed.container.default shouldBe light.colors.accent.solid
            style.completed.content.default shouldBe light.colors.accent.onSolid
            style.current.border.default shouldBe light.colors.accent.solid
            style.upcoming.border.default shouldBe light.colors.stroke.strong
            style.titleColor shouldBe light.colors.content.strong
            style.upcomingTitleColor shouldBe light.colors.content.subtle
            style.separatorColor shouldBe light.colors.stroke.default
            style.completedSeparatorColor shouldBe light.colors.accent.solid
            style.outline.color shouldBe light.colors.stroke.focus
            style.completedIcon shouldBe Lucide.Check
            style.disabledAlpha shouldBe light.disabledAlpha
        }

        test("speak the language of the theme") {
            val style = styles.resolve(light, StepsSize.Default)
            val german = styles.resolve(light.copy(formats = formatsOf("de")), StepsSize.Default)

            style.number(2) shouldBe SECOND
            style.positionLabel(2, COUNT) shouldBe "Step 2 of 4"
            style.completedLabel shouldBe "Completed"
            style.currentLabel shouldBe "Current step"
            style.upcomingLabel shouldBe "Not started"
            german.positionLabel(2, COUNT) shouldBe "Schritt 2 von 4"
            german.currentLabel shouldBe "Aktueller Schritt"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
                .message shouldBe "No default style for the steps size $Unknown."
        }
    }

    context("showing") {
        test("says the place and the state of every step and offers nothing to press") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Steps(current = 1) {
                            step(title = ACCOUNT)
                            step(title = PLAN)
                            step(title = PAYMENT)
                        }
                    }
                }

                stateOf(ACCOUNT) shouldBe "Step 1 of 3, Completed"
                stateOf(PLAN) shouldBe "Step 2 of 3, Current step"
                stateOf(PAYMENT) shouldBe "Step 3 of 3, Not started"
                val plan = onNodeWithText(PLAN).fetchSemanticsNode().config
                (SemanticsActions.OnClick in plan) shouldBe false
                onNodeWithText("1", useUnmergedTree = true).assertDoesNotExist()
                onNodeWithText(SECOND, useUnmergedTree = true).assertExists()
                onNodeWithText("3", useUnmergedTree = true).assertExists()
                findings() shouldBe emptyList()
            }
        }

        test("marks every step as done once the current place lies behind the last") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Steps(current = 2) {
                            step(title = ACCOUNT)
                            step(title = PLAN)
                        }
                    }
                }

                stateOf(ACCOUNT) shouldBe "Step 1 of 2, Completed"
                stateOf(PLAN) shouldBe "Step 2 of 2, Completed"
            }
        }

        test("shows the content of the current step only, in a row and in a column") {
            Orientation.entries.forEach { orientation ->
                runComposeUiTest {
                    setContent { Themed { Checkout(log = {}, orientation = orientation) } }

                    onNodeWithText(PLAN_FORM).assertExists()
                    onNodeWithText("Account form").assertDoesNotExist()
                    onNodeWithText(REVIEW).performClick()
                    onNodeWithText("Review form").assertExists()
                    onNodeWithText(PLAN_FORM).assertDoesNotExist()
                    onNodeWithText("Who you are", useUnmergedTree = true).assertExists()
                }
            }
        }

        test("lays the steps side by side in a row and below each other in a column") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Checkout(log = {})
                        Steps(current = 0, orientation = Orientation.Vertical) {
                            step(title = "First")
                            step(title = "Second")
                        }
                    }
                }

                val account = onNodeWithText(ACCOUNT).getUnclippedBoundsInRoot()
                val plan = onNodeWithText(PLAN).getUnclippedBoundsInRoot()
                val first = onNodeWithText("First").getUnclippedBoundsInRoot()
                val second = onNodeWithText("Second").getUnclippedBoundsInRoot()
                (plan.left > account.right) shouldBe true
                (second.top > first.bottom) shouldBe true
                second.left shouldBe first.left
            }
        }
    }

    context("choosing") {
        test("gives the step that is pressed and marks the current one") {
            val chosen = runLoggingComposeUiTest<Int> { log ->
                setContent { Themed { Checkout(log = log) } }

                onNodeWithText(PLAN).assertIsSelected()
                val role = onNodeWithText(PLAN).fetchSemanticsNode().config[SemanticsProperties.Role]
                role shouldBe Role.Tab
                onNodeWithText(REVIEW).performClick()
                onNodeWithText(REVIEW).assertIsSelected()
                onNodeWithText(PLAN).assertIsNotSelected()
                stateOf(PLAN) shouldBe "Step 2 of 4, Completed"
                onNodeWithText(ACCOUNT).performClick()
                onNodeWithText(PAYMENT).assertIsNotEnabled()
                onNodeWithText(PAYMENT).performClick()
                findings() shouldBe emptyList()
            }

            chosen.joinToString(separator = " ") shouldBe "3 0"
        }

        test("gives the step the keyboard is on with Enter and Space") {
            val chosen = runLoggingComposeUiTest<Int> { log ->
                setContent { Themed { Checkout(log = log) } }

                onNodeWithText(ACCOUNT).requestFocus()
                onNodeWithText(ACCOUNT).performKeyInput { pressKey(Key.Enter) }
                onNodeWithText(REVIEW).requestFocus()
                onNodeWithText(REVIEW).performKeyInput { pressKey(Key.Spacebar) }
            }

            chosen.joinToString(separator = " ") shouldBe "0 3"
        }

        test("keeps the steps beyond the next one closed while the steps are linear") {
            val chosen = runLoggingComposeUiTest<Int> { log ->
                setContent {
                    Themed {
                        var current by remember { mutableIntStateOf(0) }
                        Steps(
                            current = current,
                            onCurrentChange = { next ->
                                current = next
                                log(next)
                            },
                            isLinear = true,
                        ) {
                            step(title = ACCOUNT)
                            step(title = PLAN)
                            step(title = REVIEW)
                        }
                    }
                }

                onNodeWithText(REVIEW).assertIsNotEnabled()
                onNodeWithText(REVIEW).performClick()
                onNodeWithText(PLAN).assertIsEnabled()
                onNodeWithText(PLAN).performClick()
                onNodeWithText(REVIEW).assertIsEnabled()
                onNodeWithText(REVIEW).performClick()
                onNodeWithText(ACCOUNT).performClick()
            }

            chosen shouldBe listOf(1, 2, 0)
        }
    }

    context("look") {
        test("shows the indicator that replaces the number and the check") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Steps(
                            current = 1,
                            indicator = { index, status ->
                                Box(modifier = Modifier.size(6.dp).testTag(DOT + index + status))
                            },
                        ) {
                            step(title = ACCOUNT)
                            step(title = PLAN)
                        }
                    }
                }

                val done = onAllNodesWithTag(DOT + 0 + StepStatus.Completed, useUnmergedTree = true)
                val current = onAllNodesWithTag(DOT + 1 + StepStatus.Current, useUnmergedTree = true)
                done.fetchSemanticsNodes().size.shouldBe(expected = 1)
                current.fetchSemanticsNodes().size.shouldBe(expected = 1)
                onNodeWithText(SECOND, useUnmergedTree = true).assertDoesNotExist()
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = stepsStyle(StepsSize.Sm).copy(
                            number = { step -> "No $step" },
                            currentLabel = "Now",
                            gap = 20.dp,
                            indicatorSize = 30.dp,
                            triggerPadding = 0.dp,
                        )
                        Steps(current = 0, style = style) {
                            step(title = ACCOUNT)
                            step(title = PLAN)
                        }
                    }
                }

                stateOf(ACCOUNT) shouldBe "Step 1 of 2, Now"
                val number = onNodeWithText("No 2", useUnmergedTree = true).getUnclippedBoundsInRoot()
                val title = onNodeWithText(PLAN, useUnmergedTree = true).getUnclippedBoundsInRoot()
                val step = onNodeWithText(PLAN).getUnclippedBoundsInRoot()
                title.left - step.left shouldBe 50.dp
                (number.left >= step.left && number.right <= step.left + 30.dp) shouldBe true
            }
        }
    }
})
