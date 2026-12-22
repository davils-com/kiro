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

package com.davils.kiro.ui.components.relativetime

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.UtcOffset
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val TOKYO_HOURS: Int = 9
private const val SECOND: Long = 1_000L
private const val LONDON: String = "London"
private const val TOKYO: String = "Tokyo"
private const val TODAY: String = "2026-12-20"
private const val TOMORROW: String = "2026-12-21"
private const val UTC: String = "GMT"
private const val TOKYO_OFFSET: String = "GMT+9"
private const val DIVIDER_ROW: Int = 44
private const val DIVIDER_COLUMN: Int = 100

private val zones: List<RelativeTimeZone> = listOf(
    RelativeTimeZone(label = LONDON, offset = UtcOffset.ZERO),
    RelativeTimeZone(label = TOKYO, offset = UtcOffset(hours = TOKYO_HOURS)),
)

@OptIn(ExperimentalTestApi::class)
class RelativeTimeTest : FunSpec({
    val light = Theme.light()
    val style = RelativeTimeStyles.Default.resolve(light)
    val evening = Instant.parse("2026-12-20T23:30:15Z")

    context("styles") {
        test("derive the rows from the tokens of the theme") {
            style.rowGap shouldBe light.spacing(steps = 3f)
            style.gap shouldBe light.spacing(steps = 4f)
            style.textGap shouldBe light.spacing(steps = 0.5f)
            style.divider shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.labelColor shouldBe light.colors.content.strong
            style.dateColor shouldBe light.colors.content.subtle
            style.timeColor shouldBe light.colors.content.strong
            style.timeStyle.fontSize shouldBe light.typography.scale.xl.fontSize
        }

        test("write the date and the time with the formats of the theme") {
            style.dateText(LocalDate.parse(TODAY)) shouldBe TODAY
            style.timeText(LocalTime.parse("18:30:05")) shouldBe "18:30"
            style.offsetText(UtcOffset(hours = TOKYO_HOURS)) shouldBe TOKYO_OFFSET
            style.offsetText(UtcOffset.ZERO) shouldBe UTC
        }
    }

    context("zone") {
        test("is a value with a copy") {
            val zone = zones.first()

            (zone.copy() == zone) shouldBe true
            (zone.copy(label = "Lisbon") == zone) shouldBe false
            zone.hashCode() shouldBe zone.copy().hashCode()
            zone.toString() shouldBe "RelativeTimeZone(label=London, timeZone=Z)"
        }
    }

    context("relative time") {
        test("shows the date and the time of every zone as one text per row") {
            runComposeUiTest {
                setContent {
                    Themed { RelativeTime(zones = zones, modifier = Modifier.width(240.dp), now = { evening }) }
                }

                onNodeWithText(LONDON).assertTextEquals(LONDON, TODAY, "23:30", UTC)
                onNodeWithText(TOKYO).assertTextEquals(TOKYO, TOMORROW, "08:30", TOKYO_OFFSET)
            }
        }

        test("reads the clock again with every tick, for all rows at once") {
            runComposeUiTest {
                val instants = mutableListOf(evening)
                mainClock.autoAdvance = false
                setContent {
                    Themed { RelativeTime(zones = zones, modifier = Modifier.width(240.dp), now = instants::last) }
                }

                instants += evening + 45.seconds
                mainClock.advanceTimeBy(SECOND)
                onNodeWithText(LONDON).assertTextEquals(LONDON, TODAY, "23:31", UTC)
                onNodeWithText(TOKYO).assertTextEquals(TOKYO, TOMORROW, "08:31", TOKYO_OFFSET)
            }
        }

        test("draws a changed style: the formats, the space between the rows and the divider") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = relativeTimeStyle().copy(
                            rowGap = 20.dp,
                            divider = Border(width = 2.dp, color = Color.Red),
                            dateText = { _ -> "today" },
                            timeText = { time -> "${time.hour} h" },
                        )
                        RelativeTime(
                            zones = zones,
                            modifier = Modifier.width(240.dp).testTag(TAG),
                            now = { evening },
                            style = changed,
                            row = { zone, time, _ -> Text(text = "${zone.label} ${changed.timeText(time.time)}") },
                        )
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(88.dp)
                onNodeWithText("Tokyo 8 h").assertExists()
                val pixels = node.captureToImage().toPixelMap()
                pixels[DIVIDER_COLUMN, DIVIDER_ROW] shouldBe Color.Red
            }
        }

        test("writes the offset of a row with a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        RelativeTimeRow(
                            zone = zones.last(),
                            time = LocalDateTime.parse("2026-12-21T08:30:15"),
                            offset = UtcOffset(hours = TOKYO_HOURS),
                            modifier = Modifier.testTag(TAG),
                            style = relativeTimeStyle().copy(offsetText = { offset -> "Tokyo time $offset" }),
                        )
                    }
                }

                onNodeWithTag(TAG).assertTextEquals(TOKYO, TOMORROW, "08:30", "Tokyo time +09:00")
            }
        }

        test("takes another row") {
            runComposeUiTest {
                setContent {
                    Themed {
                        RelativeTime(
                            zones = zones,
                            modifier = Modifier.width(240.dp),
                            now = { evening },
                            row = { zone, time, _ -> Text(text = "${zone.label} at ${time.hour}") },
                        )
                    }
                }

                onNodeWithText("London at 23").assertExists()
                onNodeWithText("Tokyo at 8").assertExists()
                onNodeWithText(TODAY).assertDoesNotExist()
            }
        }
    }

    context("time zone") {
        test("follows daylight saving time and falls back where the name is unknown") {
            val berlin = RelativeTimeZone.of(label = "Berlin", id = "Europe/Berlin", fallback = UtcOffset.ZERO)
            val unknown = RelativeTimeZone.of(label = "Mars", id = "Mars/Base", fallback = UtcOffset(hours = 1))

            berlin.offsetAt(Instant.parse("2026-01-15T12:00:00Z")) shouldBe UtcOffset(hours = 1)
            berlin.offsetAt(Instant.parse("2026-07-15T12:00:00Z")) shouldBe UtcOffset(hours = 2)
            unknown.offsetAt(Instant.parse("2026-07-15T12:00:00Z")) shouldBe UtcOffset(hours = 1)
        }
    }
})
