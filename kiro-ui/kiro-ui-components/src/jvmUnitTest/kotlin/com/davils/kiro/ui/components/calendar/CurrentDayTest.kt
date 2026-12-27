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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val berlin: TimeZone = TimeZoneContext.System.get("Europe/Berlin")

class CurrentDayTest : FunSpec({
    test("looks at the clock again at midnight and at least once a minute") {
        untilNextLook(now = Instant.parse("2026-12-24T10:00:00Z"), zone = berlin) shouldBe 1.minutes
        untilNextLook(now = Instant.parse("2026-12-24T22:59:50Z"), zone = berlin) shouldBe 10.seconds
    }

    test("knows the midnight before and after the clocks change") {
        untilNextLook(now = Instant.parse("2026-10-24T21:59:55Z"), zone = berlin) shouldBe 5.seconds
        untilNextLook(now = Instant.parse("2026-10-25T22:59:55Z"), zone = berlin) shouldBe 5.seconds
    }
})
