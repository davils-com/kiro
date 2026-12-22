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

package com.davils.kiro.ui.core.typography

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ClocksTest : FunSpec({
    test("write minutes and seconds below an hour") {
        clockOf(0.seconds) shouldBe "0:00"
        clockOf(9.seconds) shouldBe "0:09"
        clockOf(12.minutes + 5.seconds) shouldBe "12:05"
    }

    test("write hours once there is one") {
        clockOf(1.hours + 1.minutes + 1.seconds) shouldBe "1:01:01"
    }

    test("write a negative time as the start") {
        clockOf((-1).seconds) shouldBe "0:00"
    }
})
