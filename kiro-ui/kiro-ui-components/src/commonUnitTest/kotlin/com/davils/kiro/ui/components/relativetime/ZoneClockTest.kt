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

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.UtcOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val TOKYO_HOURS: Int = 9
private const val NEW_YORK_HOURS: Int = -5
private const val DELHI_MINUTES: Int = 30
private const val DELHI_HOURS: Int = 5

class ZoneClockTest : FunSpec({
    val clock = ZoneClock(tick = 1.seconds)
    val evening = Instant.parse("2026-12-20T23:30:15.250Z")

    test("waits until the next tick begins") {
        clock.untilNext(evening) shouldBe 750.milliseconds
        clock.untilNext(Instant.parse("2026-12-20T23:30:15Z")) shouldBe 1.seconds
        ZoneClock(tick = 1.minutes).untilNext(evening) shouldBe 44.seconds + 750.milliseconds
    }

    test("gives the date and the time of a zone, also across midnight") {
        val tokyo = clock.timeIn(now = evening, offset = UtcOffset(hours = TOKYO_HOURS))
        val newYork = clock.timeIn(now = evening, offset = UtcOffset(hours = NEW_YORK_HOURS))
        val delhi = clock.timeIn(now = evening, offset = UtcOffset(hours = DELHI_HOURS, minutes = DELHI_MINUTES))

        tokyo.toString() shouldBe "2026-12-21T08:30:15.250"
        newYork.toString() shouldBe "2026-12-20T18:30:15.250"
        delhi.toString() shouldBe "2026-12-21T05:00:15.250"
    }

    test("is equal to a clock with the same tick and refuses a tick below a millisecond") {
        (clock == ZoneClock(tick = 1.seconds)) shouldBe true
        (clock == ZoneClock(tick = 1.minutes)) shouldBe false
        clock.hashCode() shouldBe ZoneClock(tick = 1.seconds).hashCode()
        shouldThrow<IllegalArgumentException> { ZoneClock(tick = Duration.ZERO) }
    }
})
