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

package com.davils.kiro.ui.map

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe

private const val TOLERANCE: Double = 1e-9
private const val BERLIN: Double = 52.52
private const val EAST: Double = 90.0
private const val POLE: Double = 90.0
private const val HALF: Double = 0.5
private const val THREE_QUARTERS: Double = 0.75

class MercatorTest : FunSpec({
    test("the longitude runs from zero in the west to one in the east") {
        worldXOf(-POLE * 2) shouldBe 0.0
        worldXOf(0.0) shouldBe HALF
        worldXOf(POLE * 2) shouldBe 1.0
        longitudeOf(THREE_QUARTERS) shouldBe EAST
        longitudeOf(1.0 + THREE_QUARTERS) shouldBe EAST
    }

    test("the latitude runs from zero in the north to one in the south and comes back") {
        worldYOf(0.0) shouldBe (HALF plusOrMinus TOLERANCE)
        worldYOf(MAX_LATITUDE) shouldBe (0.0 plusOrMinus TOLERANCE)
        worldYOf(-MAX_LATITUDE) shouldBe (1.0 plusOrMinus TOLERANCE)
        latitudeOf(worldYOf(BERLIN)) shouldBe (BERLIN plusOrMinus TOLERANCE)
    }

    test("a latitude beyond the limit of the projection stays at the limit") {
        worldYOf(POLE) shouldBe worldYOf(MAX_LATITUDE)
        worldYOf(-POLE) shouldBe worldYOf(-MAX_LATITUDE)
    }
})
