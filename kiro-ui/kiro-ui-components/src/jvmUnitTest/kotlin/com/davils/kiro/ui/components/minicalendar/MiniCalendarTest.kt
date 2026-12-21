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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.calendar.LocalClock
import com.davils.kiro.ui.components.calendar.LocalTimeZone
import com.davils.kiro.ui.components.calendar.fixture.FixedClock
import com.davils.kiro.ui.components.calendar.fixture.fixedDay
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

private const val TODAY: String = "Tuesday, November 10, 2026, Today"
private const val WEDNESDAY: String = "Wednesday, November 11, 2026"
private const val THURSDAY: String = "Thursday, November 12, 2026"
private const val SATURDAY: String = "Saturday, November 14, 2026"
private const val SUNDAY: String = "Sunday, November 15, 2026"
private const val MONDAY_BEFORE: String = "Monday, November 9, 2026"
private const val MONDAY_AFTER: String = "Monday, November 16, 2026"
private const val EARLIER: String = "Show earlier days"
private const val LATER: String = "Show later days"
private const val WEEK: Int = 7

@Composable
private fun Fixed(content: @Composable () -> Unit) {
    Themed {
        CompositionLocalProvider(
            LocalClock provides FixedClock,
            LocalTimeZone provides TimeZone.UTC,
            content = content,
        )
    }
}

@Composable
private fun Days(log: (LocalDate?) -> Unit, min: LocalDate? = null, max: LocalDate? = null, enabled: Boolean = true) {
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    MiniCalendar(
        selected = selected,
        onSelectedChange = { next ->
            selected = next
            log(next)
        },
        min = min,
        max = max,
        enabled = enabled,
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.focusedDay(): String? {
    val node = onNode(isFocused()).fetchSemanticsNode()
    val names = node.config.getOrNull(SemanticsProperties.ContentDescription)
    return names?.firstOrNull()
}

@OptIn(ExperimentalTestApi::class)
class MiniCalendarTest : FunSpec({
    val light = Theme.light()
    val style = MiniCalendarStyles.Default.resolve(light)

    context("styles") {
        test("take the sizes, the colors, the buttons and the icons from the theme") {
            style.dayWidth shouldBe light.sizes.lg.height
            style.day.content.default shouldBe light.colors.content.strong
            style.selected.container.default shouldBe light.colors.accent.solid
            style.selected.content.default shouldBe light.colors.accent.onSolid
            style.selectedWeekdayColor shouldBe light.colors.accent.onSolid
            style.weekdayColor shouldBe light.colors.content.subtle
            style.todayBorder.color shouldBe light.colors.stroke.strong
            style.todayBorder.width shouldBe light.borders.thin
            style.ringWidth shouldBe light.focusRing.width
            style.navButton shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.previousIcon shouldBe Lucide.ChevronLeft
            style.nextIcon shouldBe Lucide.ChevronRight
            style.disabledAlpha shouldBe light.disabledAlpha
        }

        test("speak and write dates in the language of the theme") {
            val german = MiniCalendarStyles.Default.resolve(light.copy(formats = formatsOf("de")))

            style.previousLabel shouldBe EARLIER
            style.nextLabel shouldBe LATER
            style.todayLabel shouldBe "Today"
            style.formatter.day(fixedDay) shouldBe "Tuesday, November 10, 2026"
            german.previousLabel shouldBe "Frühere Tage anzeigen"
            german.todayLabel shouldBe "Heute"
            german.formatter.day(fixedDay) shouldBe "Dienstag, 10. November 2026"
        }
    }

    context("days") {
        test("shows five days from today, names each by its date and marks today") {
            runComposeUiTest {
                setContent { Fixed { Days(log = {}) } }

                onNodeWithContentDescription(TODAY).assertExists()
                onNodeWithContentDescription(SATURDAY).assertExists()
                onNodeWithContentDescription(SUNDAY).assertDoesNotExist()
                onNodeWithContentDescription(MONDAY_BEFORE).assertDoesNotExist()
                val wednesday = onNodeWithContentDescription(WEDNESDAY).fetchSemanticsNode().config
                val texts = wednesday[SemanticsProperties.Text]
                texts.map { text -> text.text } shouldBe listOf("We", "11")
                findings() shouldBe emptyList()
            }
        }

        test("gives the day that is pressed, and none when the selected day is pressed") {
            val chosen = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent { Fixed { Days(log = log) } }

                onNodeWithContentDescription(WEDNESDAY).assertIsOff()
                onNodeWithContentDescription(WEDNESDAY).performClick()
                onNodeWithContentDescription(WEDNESDAY).assertIsOn()
                onNodeWithContentDescription(THURSDAY).performClick()
                onNodeWithContentDescription(WEDNESDAY).assertIsOff()
                onNodeWithContentDescription(THURSDAY).performClick()
                onNodeWithContentDescription(THURSDAY).assertIsOff()
            }

            chosen shouldBe listOf(
                LocalDate(year = 2026, month = 11, day = 11),
                LocalDate(year = 2026, month = 11, day = 12),
                null,
            )
        }

        test("shows as many days as its state holds and starts where the state says") {
            runComposeUiTest {
                setContent {
                    Fixed {
                        val state = rememberMiniCalendarState(
                            initialStart = LocalDate(year = 2026, month = 11, day = 9),
                            days = WEEK,
                        )
                        MiniCalendar(selected = null, onSelectedChange = {}, state = state)
                    }
                }

                onNodeWithContentDescription(MONDAY_BEFORE).assertExists()
                onNodeWithContentDescription(SUNDAY).assertExists()
                onNodeWithContentDescription(MONDAY_AFTER).assertDoesNotExist()
            }
        }

        test("turns the page with its buttons") {
            runComposeUiTest {
                setContent { Fixed { Days(log = {}) } }

                onNodeWithContentDescription(LATER).performClick()
                onNodeWithContentDescription(SUNDAY).assertExists()
                onNodeWithContentDescription(TODAY).assertDoesNotExist()
                onNodeWithContentDescription(EARLIER).performClick()
                onNodeWithContentDescription(EARLIER).performClick()
                onNodeWithContentDescription(MONDAY_BEFORE).assertExists()
                onNodeWithContentDescription(TODAY).assertDoesNotExist()
            }
        }
    }

    context("keys") {
        test("move by a day and turn the page at the ends of the line") {
            runComposeUiTest {
                setContent { Fixed { Days(log = {}) } }

                onNodeWithContentDescription(TODAY).requestFocus()
                press(Key.DirectionRight)
                focusedDay() shouldBe WEDNESDAY
                press(Key.MoveEnd)
                focusedDay() shouldBe SATURDAY
                press(Key.DirectionRight)
                focusedDay() shouldBe SUNDAY
                onNodeWithContentDescription(TODAY).assertDoesNotExist()
                press(Key.DirectionLeft)
                focusedDay() shouldBe SATURDAY
                onNodeWithContentDescription(TODAY).assertExists()
                press(Key.MoveHome)
                focusedDay() shouldBe TODAY
                press(Key.DirectionLeft)
                focusedDay() shouldBe MONDAY_BEFORE
            }
        }

        test("select the day the keyboard is on with Enter and Space") {
            val chosen = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent { Fixed { Days(log = log) } }

                onNodeWithContentDescription(TODAY).requestFocus()
                press(Key.DirectionRight)
                press(Key.Enter)
                press(Key.Spacebar)
            }

            chosen shouldBe listOf(LocalDate(year = 2026, month = 11, day = 11), null)
        }
    }

    context("limits") {
        test("close the days before the first and after the last day and rest the buttons there") {
            val chosen = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Fixed {
                        Days(
                            log = log,
                            min = LocalDate(year = 2026, month = 11, day = 11),
                            max = LocalDate(year = 2026, month = 11, day = 12),
                        )
                    }
                }

                onNodeWithContentDescription(TODAY).assertIsNotEnabled()
                onNodeWithContentDescription(TODAY).performClick()
                onNodeWithContentDescription(SATURDAY).assertIsNotEnabled()
                onNodeWithContentDescription(EARLIER).assertIsNotEnabled()
                onNodeWithContentDescription(LATER).assertIsNotEnabled()
                onNodeWithContentDescription(WEDNESDAY).assertIsEnabled()
                onNodeWithContentDescription(WEDNESDAY).requestFocus()
                press(Key.DirectionLeft)
                focusedDay() shouldBe WEDNESDAY
                press(Key.DirectionRight)
                press(Key.DirectionRight)
                focusedDay() shouldBe THURSDAY
            }

            chosen shouldBe emptyList()
        }

        test("leave a disabled calendar alone") {
            val chosen = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent { Fixed { Days(log = log, enabled = false) } }

                onNodeWithContentDescription(WEDNESDAY).assertIsNotEnabled()
                onNodeWithContentDescription(WEDNESDAY).performClick()
                onNodeWithContentDescription(LATER).assertIsNotEnabled()
            }

            chosen shouldBe emptyList()
        }
    }

    context("look") {
        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Fixed {
                        val changed = miniCalendarStyle().copy(
                            dayWidth = 60.dp,
                            gap = 10.dp,
                            todayLabel = "This day",
                            nextLabel = "On",
                        )
                        MiniCalendar(selected = null, onSelectedChange = {}, style = changed)
                    }
                }

                val today = onNodeWithContentDescription("Tuesday, November 10, 2026, This day")
                today.assertWidthIsEqualTo(60.dp)
                val next = onNodeWithContentDescription(WEDNESDAY).getUnclippedBoundsInRoot()
                next.left - today.getUnclippedBoundsInRoot().left shouldBe 70.dp
                onNodeWithContentDescription("On").assertExists()
            }
        }
    }
})
