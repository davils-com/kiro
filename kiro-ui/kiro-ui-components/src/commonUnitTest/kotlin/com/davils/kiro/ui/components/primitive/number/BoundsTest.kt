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

package com.davils.kiro.ui.components.primitive.number

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.number

private const val HALF: Float = 0.5f

class BoundsTest : FunSpec({
    context("a number within a range") {
        listOf(
            Float.NaN to 1f,
            Float.NEGATIVE_INFINITY to 1f,
            Float.POSITIVE_INFINITY to 2f,
            0f to 1f,
            1f + HALF to 1f + HALF,
        ).forEach { [number, expected] ->
            test("is $expected for $number") { number.within(1f..2f) shouldBe expected }
        }

        test("is a fraction between zero and one") {
            Float.NaN.fraction() shouldBe 0f
            HALF.fraction() shouldBe HALF
            2f.fraction() shouldBe 1f
        }
    }
})
