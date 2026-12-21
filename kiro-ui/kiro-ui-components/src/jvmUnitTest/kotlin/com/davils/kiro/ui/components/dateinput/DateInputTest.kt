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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.components.dateinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.components.calendar.LocalClock
import com.davils.kiro.ui.components.calendar.LocalTimeZone
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

private const val EMPTY: String = "Empty"
private const val YEAR: String = "Year"
private const val MONTH: String = "Month"
private const val DAY: String = "Day"
private const val HOUR: String = "Hour"
private const val MINUTE: String = "Minute"

private val christmas: LocalDate = december(day = 24)

private val german: Formats = Formats(
    language = Language(
        tag = LanguageTag.of("de"),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = "d.fmt.short=dd.MM.y\ndt.short={1}, {0}"),
        regions = emptyMap(),
    ),
    isDraftAllowed = true,
)

private val clock: Clock = object : Clock {
    override fun now(): Instant = Instant.parse("2026-12-20T09:41:00Z")
}

private val spinButtons: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

private fun december(day: Int): LocalDate = LocalDate(year = 2026, month = 12, day = day)

@Composable
private fun Subject(
    log: (LocalDate?) -> Unit = {},
    initial: LocalDate? = null,
    min: LocalDate? = null,
    max: LocalDate? = null,
    enabled: Boolean = true,
) {
    CompositionLocalProvider(LocalClock provides clock, LocalTimeZone provides TimeZone.UTC) {
        var date by remember { mutableStateOf(initial) }
        DateInput(
            value = date,
            onValueChange = { next ->
                date = next
                log(next)
            },
            min = min,
            max = max,
            enabled = enabled,
        )
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(keys: List<Key>) {
    keys.forEach { key ->
        onNode(isFocused()).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.parts(): List<String?> {
    waitForIdle()
    val nodes = onAllNodes(spinButtons).fetchSemanticsNodes()
    return nodes.map { node -> node.spoken }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.stateOf(part: String): String? {
    val node = onNodeWithContentDescription(part).fetchSemanticsNode()
    return node.config.getOrNull(SemanticsProperties.StateDescription)
}

@OptIn(ExperimentalTestApi::class)
class DateInputTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("build the field from the medium control and show the focused part in the accent") {
            val style = DateInputStyles.Default.resolve(light)

            style.height shouldBe light.sizes.md.height
            style.borderWidth shouldBe light.borders.thin
            style.ringWidth shouldBe light.focusRing.width
            style.focusColor shouldBe light.colors.accent.solid
            style.focusContent shouldBe light.colors.accent.onSolid
            style.placeholderColor shouldBe light.colors.content.subtle
            style.textStyle.fontFeatureSettings shouldBe "tnum"
            style.disabledAlpha shouldBe light.disabledAlpha
        }

        test("name the parts and their placeholders in English by default") {
            val style = DateInputStyles.Default.resolve(light)

            DateSegment.entries.map(style.segmentLabel) shouldContainExactly listOf(DAY, MONTH, YEAR, HOUR, MINUTE)
            DateSegment.entries.map(style.segmentPlaceholder).joinToString(separator = " ") shouldBe "dd mm yyyy hh mm"
            style.emptyLabel shouldBe EMPTY
        }
    }

    context("date input") {
        test("shows a spin button for every part with a placeholder while it is empty") {
            runComposeUiTest {
                setContent {
                    Themed { Subject() }
                }

                parts() shouldContainExactly listOf(YEAR, MONTH, DAY)
                onNodeWithText("yyyy").assertExists()
                onNodeWithText("dd").assertExists()
                stateOf(YEAR) shouldBe EMPTY
            }
        }

        test("fills a part with digits, moves on once it is full and reports the date when it is whole") {
            val dates = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                onNodeWithContentDescription(YEAR).performClick()
                press(listOf(Key.Two, Key.Zero, Key.Two, Key.Six))
                onNodeWithContentDescription(MONTH).assertIsFocused()
                press(listOf(Key.One, Key.Two))
                onNodeWithContentDescription(DAY).assertIsFocused()
                press(listOf(Key.NumPad2, Key.NumPad4))
                onNodeWithText("2026").assertExists()
                stateOf(DAY) shouldBe "24"
            }

            dates shouldContainExactly listOf(december(day = 2), christmas)
        }

        test("steps a part with the arrow keys up and down and starts over at its end") {
            val dates = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Themed { Subject(log = log, initial = december(day = 31)) }
                }

                onNodeWithContentDescription(DAY).performClick()
                press(listOf(Key.DirectionUp, Key.DirectionDown, Key.DirectionDown))
                onNodeWithText("30").assertExists()
            }

            dates shouldContainExactly listOf(december(day = 1), december(day = 31), december(day = 30))
        }

        test("starts an empty part at today") {
            runComposeUiTest {
                setContent {
                    Themed { Subject() }
                }

                onNodeWithContentDescription(YEAR).performClick()
                press(listOf(Key.DirectionUp, Key.DirectionRight, Key.DirectionDown))

                stateOf(YEAR) shouldBe "2026"
                stateOf(MONTH) shouldBe "12"
            }
        }

        test("moves between the parts with the arrow keys left and right and stays at the ends") {
            runComposeUiTest {
                setContent {
                    Themed { Subject(initial = christmas) }
                }

                onNodeWithContentDescription(MONTH).performClick()
                press(listOf(Key.DirectionRight))
                onNodeWithContentDescription(DAY).assertIsFocused()
                press(listOf(Key.DirectionRight))
                onNodeWithContentDescription(DAY).assertIsFocused()
                press(listOf(Key.DirectionLeft, Key.DirectionLeft, Key.DirectionLeft))
                onNodeWithContentDescription(YEAR).assertIsFocused()
            }
        }

        test("empties a part on Backspace, reports no date and steps back from an empty part") {
            val dates = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Themed { Subject(log = log, initial = christmas) }
                }

                onNodeWithContentDescription(DAY).performClick()
                press(listOf(Key.Backspace))
                onNodeWithText("dd").assertExists()
                onNodeWithContentDescription(DAY).assertIsFocused()
                press(listOf(Key.Backspace))
                onNodeWithContentDescription(MONTH).assertIsFocused()
                press(listOf(Key.Delete))
                stateOf(MONTH) shouldBe EMPTY
            }

            dates shouldContainExactly listOf(null)
        }

        test("holds no date outside of its limits and shows the invalid state") {
            val dates = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Themed { Subject(log = log, initial = christmas, max = christmas) }
                }

                onNodeWithContentDescription(DAY).performClick()
                press(listOf(Key.DirectionUp))
                val refused = onNodeWithContentDescription(YEAR).fetchSemanticsNode()
                refused.config.getOrNull(SemanticsProperties.Error) shouldNotBe null
                press(listOf(Key.DirectionDown))
                val taken = onNodeWithContentDescription(YEAR).fetchSemanticsNode()
                taken.config.getOrNull(SemanticsProperties.Error) shouldBe null
            }

            dates shouldContainExactly listOf(null, christmas)
        }

        test("takes a number from a screen reader") {
            val dates = runLoggingComposeUiTest<LocalDate?> { log ->
                setContent {
                    Themed { Subject(log = log, initial = christmas) }
                }

                onNodeWithContentDescription(DAY).performSemanticsAction(SemanticsActions.SetProgress) { set ->
                    val _ = set(1f)
                }
                waitForIdle()
                val month = onNodeWithContentDescription(MONTH).fetchSemanticsNode()
                val range = month.config[SemanticsProperties.ProgressBarRangeInfo]
                range.current.shouldBe(expected = 12f)
                range.range.endInclusive.shouldBe(expected = 12f)
            }

            dates shouldContainExactly listOf(december(day = 1))
        }

        test("can not be changed while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { Subject(initial = christmas, enabled = false) }
                }

                onNodeWithContentDescription(DAY).assertIsNotEnabled()
                onNodeWithContentDescription(YEAR).assertIsNotEnabled()
            }
        }

        test("is named by the label of its field, part by part") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field {
                            FieldLabel("Due date")
                            DateInput(value = christmas, onValueChange = {})
                        }
                    }
                }

                parts() shouldContainExactly listOf("Due date, $YEAR", "Due date, $MONTH", "Due date, $DAY")
            }
        }

        test("follows the order and the separators of the language of the theme") {
            runComposeUiTest {
                setContent {
                    Themed(theme = light.copy(formats = german)) {
                        DateInput(value = christmas, onValueChange = {})
                    }
                }

                parts() shouldContainExactly listOf("Tag", "Monat", "Jahr")
                onNodeWithText("24").assertExists()
            }
        }

        test("shows the texts of a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        DateInput(
                            value = null,
                            onValueChange = {},
                            style = dateInputStyle().copy(
                                segmentLabel = { segment -> "Part ${segment.name}" },
                                segmentPlaceholder = { "--" },
                                emptyLabel = "Nothing",
                            ),
                        )
                    }
                }

                parts() shouldContainExactly listOf("Part Year", "Part Month", "Part Day")
                stateOf("Part Day") shouldBe "Nothing"
            }
        }
    }

    context("date and time input") {
        test("adds the hour and the minute and reports the moment once every part is filled") {
            val moments = runLoggingComposeUiTest<LocalDateTime?> { log ->
                setContent {
                    Themed {
                        var moment by remember { mutableStateOf<LocalDateTime?>(null) }
                        DateTimeInput(
                            value = moment,
                            onValueChange = { next ->
                                moment = next
                                log(next)
                            },
                        )
                    }
                }

                parts() shouldContainExactly listOf(YEAR, MONTH, DAY, HOUR, MINUTE)
                onNodeWithContentDescription(YEAR).performClick()
                press(listOf(Key.Two, Key.Zero, Key.Two, Key.Six, Key.One, Key.Two, Key.Two, Key.Four))
                onNodeWithContentDescription(HOUR).assertIsFocused()
                press(listOf(Key.Nine, Key.Four, Key.One))
            }

            moments shouldContainExactly listOf(
                LocalDateTime(year = 2026, month = 12, day = 24, hour = 9, minute = 4),
                LocalDateTime(year = 2026, month = 12, day = 24, hour = 9, minute = 41),
            )
        }

        test("stops at the hour when the options say so and writes the time behind the date of the language") {
            runComposeUiTest {
                setContent {
                    Themed(theme = light.copy(formats = german)) {
                        DateTimeInput(
                            value = LocalDateTime(year = 2026, month = 12, day = 24, hour = 9, minute = 0),
                            onValueChange = {},
                            options = DateTimeInputOptions(granularity = DateGranularity.Hour),
                        )
                    }
                }

                parts() shouldContainExactly listOf("Tag", "Monat", "Jahr", "Stunde")
                onNodeWithText("09").assertExists()
            }
        }
    }
})
