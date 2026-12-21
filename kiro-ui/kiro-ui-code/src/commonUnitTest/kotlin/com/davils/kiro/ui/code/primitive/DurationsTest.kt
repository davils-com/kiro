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

package com.davils.kiro.ui.code.primitive

import com.davils.kiro.ui.code.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val SHORT: Int = 450
private const val LONG: Int = 1_250
private const val ODD: Int = 12_346

class DurationsTest : FunSpec({
    val english = formatsOf("en")

    test("writes a duration below a second in milliseconds") {
        durationTextOf(duration = SHORT.milliseconds, formats = english) shouldBe "450 ms"
        durationTextOf(duration = (-1).milliseconds, formats = english) shouldBe "0 ms"
    }

    test("writes a longer duration in seconds with at most two digits after the point") {
        durationTextOf(duration = LONG.milliseconds, formats = english) shouldBe "1.25 s"
        durationTextOf(duration = ODD.milliseconds, formats = english) shouldBe "12.35 s"
    }
})
