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

package com.davils.kiro.ui.code.testresults

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.pixelsOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val GREEN: String = "CartTest"
private const val RED: String = "CheckoutTest"
private const val ADDS: String = "adds an item"
private const val PAYS: String = "pays with a card"
private const val FAILURE: String = "expected 200 but was 402"
private const val STACK: String = "at CheckoutTest.pays(CheckoutTest.kt:31)"
private const val TWO_PASSED: String = "Passed: 2"
private const val ONE_FAILED: String = "Failed: 1"
private const val QUICK: Int = 12
private const val SUITE: Int = 40
private const val RUN: Int = 1_500
private const val BAR: Int = 20
private const val WIDTH: Int = 200

private val suites: List<TestSuite> = listOf(
    TestSuite(
        name = GREEN,
        tests = listOf(
            TestCase(name = ADDS, status = TestStatus.Passed, duration = QUICK.milliseconds),
            TestCase(name = "removes an item", status = TestStatus.Skipped),
        ),
        duration = SUITE.milliseconds,
    ),
    TestSuite(
        name = RED,
        tests = listOf(
            TestCase(name = "totals the cart", status = TestStatus.Passed),
            TestCase(name = PAYS, status = TestStatus.Failed, message = FAILURE, stackTrace = STACK),
        ),
    ),
)

@OptIn(ExperimentalTestApi::class)
class TestResultsTest : FunSpec({
    val light = Theme.light()
    val styles = TestResultsStyles.Default

    context("styles") {
        test("derive the card, the bar and the outcomes from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe light.spacing(steps = 4f)
            style.barHeight shouldBe light.spacing(steps = 1.5f)
            style.barTrack shouldBe light.colors.fill.soft
            style.barPassed shouldBe light.colors.status.success.solid
            style.barFailed shouldBe light.colors.status.critical.solid
            style.passedColor shouldBe light.colors.status.success.content
            style.failedColor shouldBe light.colors.status.critical.content
            style.skippedColor shouldBe light.colors.content.subtle
            style.iconSize shouldBe light.sizes.sm.icon
            style.stackStyle.fontFamily shouldBe light.typography.families.mono
            style.testIndent shouldBe light.spacing(steps = 1.5f)
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.passedLabel(2) shouldBe TWO_PASSED
            english.failedLabel(1) shouldBe ONE_FAILED
            english.skippedLabel(0) shouldBe "Skipped: 0"
            english.suiteCount(1, 2) shouldBe "Passed: 1 of 2"
            english.duration(2.seconds) shouldBe "2 s"
            german.suiteCount(1, 2) shouldBe "Bestanden: 1 von 2"
            german.failedStatus shouldBe "Fehlgeschlagen"
        }
    }

    context("test results") {
        test("sum up the run and open the suites with a failure") {
            runComposeUiTest {
                setContent { Themed { TestResults(suites = suites, duration = RUN.milliseconds) } }

                onNodeWithText(TWO_PASSED).assertExists()
                onNodeWithText(ONE_FAILED).assertExists()
                onNodeWithText("Skipped: 1").assertExists()
                onNodeWithText("1.5 s").assertExists()
                onNodeWithText(PAYS).assertExists()
                onNodeWithText(FAILURE).assertExists()
                onNodeWithText(STACK).assertExists()
                onNodeWithText(ADDS).assertDoesNotExist()
            }
        }

        test("show the tests of a suite when its row is pressed and name every outcome") {
            val keys = DisclosureKeys()

            runComposeUiTest {
                setContent { Themed { TestResults(suites = suites, keys = keys) } }

                onNodeWithText(PAYS).assertDoesNotExist()
                onNodeWithText(GREEN, substring = true).performClick()
                waitForIdle()
                onNodeWithText(ADDS).assertExists()
                onNodeWithText("12 ms").assertExists()
                onNodeWithText("40 ms", substring = true).assertExists()
                onAllNodesWithContentDescription("Skipped").fetchSemanticsNodes().size shouldBe 1
                onAllNodesWithContentDescription("Passed", substring = true).fetchSemanticsNodes().size shouldBe 2
            }

            keys.expanded shouldBe setOf(GREEN)
        }

        test("draw the shares of the outcomes in their colors") {
            val passed = TestCase(name = ADDS, status = TestStatus.Passed)
            val passing = listOf(TestSuite(name = GREEN, tests = listOf(passed)))

            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = testResultsStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            padding = 0.dp,
                            gap = 0.dp,
                            barShape = RectangleShape,
                            barPassed = Color.Blue,
                            barHeight = BAR.dp,
                            passedLabel = { count -> "$count green" },
                        )
                        TestResults(suites = passing, modifier = Modifier.width(WIDTH.dp).testTag(TAG), style = changed)
                    }
                }

                onNodeWithText("1 green").assertExists()
                val pixels = pixelsOf(TAG)
                val colors = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> pixels[x, y] } }
                cornerOf(TAG) shouldBe Color.Red
                colors.count { color -> color == Color.Blue } shouldBeGreaterThan WIDTH
            }
        }

        test("follow a list of suites that changes") {
            val growing = mutableStateListOf(suites.first())
            runComposeUiTest {
                setContent { Themed { TestResults(suites = growing) } }
                onNodeWithText("Failed: 0").assertExists()
                growing.add(suites.last())
                waitForIdle()
                onNodeWithText(TWO_PASSED).assertExists()
                onNodeWithText(ONE_FAILED).assertExists()
            }
        }

        test("follow the tests of a suite that change") {
            val tests = mutableStateListOf(TestCase(name = ADDS, status = TestStatus.Passed))
            val running = TestSuite(name = GREEN, tests = tests)
            runComposeUiTest {
                setContent { Themed { TestResults(suites = listOf(running)) } }
                tests.add(TestCase(name = PAYS, status = TestStatus.Failed))
                waitForIdle()
                onNodeWithText(ONE_FAILED).assertExists()
                onNodeWithText("Passed: 1 of 2", substring = true).assertExists()
            }
        }

        test("show an empty run without suites") {
            runComposeUiTest {
                setContent { Themed { TestResults(suites = emptyList()) } }

                onNodeWithText("Passed: 0").assertExists()
            }
        }
    }
})
