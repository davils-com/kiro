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

package com.davils.kiro.ui.components.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.minicalendar.MiniCalendar
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val TODAY: String = "Today"

private const val SATURDAY: String = "Saturday, October 24, 2026"
private const val SUNDAY: String = "Sunday, October 25, 2026"
private const val INSET: Int = 6

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.lookOf(day: String): Color {
    val cell = onNode(hasContentDescription(day).and(hasAnyAncestor(hasTestTag(TAG))))
    return cell.captureToImage().toPixelMap()[INSET, INSET]
}

@OptIn(ExperimentalTestApi::class)
class TodayTest : FunSpec({
    listOf(30.seconds, 9.hours).forEach { slept ->
        test("a calendar marks the new day once midnight has passed by $slept in its time zone") {
            val clock = SetClock(Instant.parse("2026-10-24T21:59:30Z"))
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalClock provides clock,
                            LocalTimeZone provides TimeZoneContext.System.get("Europe/Berlin"),
                        ) {
                            Column {
                                MiniCalendar(selected = null, onSelectedChange = {})
                                Calendar(
                                    selection = CalendarSelection.Single(null),
                                    onSelectionChange = {},
                                    modifier = Modifier.testTag(TAG),
                                )
                            }
                        }
                    }
                }
                mainClock.advanceTimeByFrame()
                onNodeWithContentDescription("$SATURDAY, $TODAY").assertExists()
                val saturday = lookOf(SATURDAY)
                val sunday = lookOf(SUNDAY)

                clock.instant += 30.seconds + slept
                mainClock.advanceTimeBy(1.minutes.inWholeMilliseconds)

                onNodeWithContentDescription("$SUNDAY, $TODAY").assertExists()
                onNodeWithContentDescription("$SATURDAY, $TODAY").assertDoesNotExist()
                lookOf(SUNDAY) shouldBe saturday
                lookOf(SATURDAY) shouldBe sunday
            }
        }
    }
})
