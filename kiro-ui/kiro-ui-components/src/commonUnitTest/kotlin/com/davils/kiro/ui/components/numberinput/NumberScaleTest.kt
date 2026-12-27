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

package com.davils.kiro.ui.components.numberinput

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NumberScaleTest : FunSpec({
    val open = NumberScale()
    val tenths = NumberScale(range = 0.0..1.0, step = 0.1)
    val odd = NumberScale(range = 1.0..9.0, step = 2.0)

    test("brings a number into the range and onto a step") {
        open.settled(value = 2.4).shouldBe(expected = 2.0)
        tenths.settled(value = 0.26).shouldBe(expected = 0.3)
        tenths.settled(value = 7.0).shouldBe(expected = 1.0)
        tenths.settled(value = -3.0).shouldBe(expected = 0.0)
        odd.settled(value = 4.2).shouldBe(expected = 5.0)
    }

    test("steps without the noise of binary fractions") {
        tenths.stepped(value = 0.1, count = 2).shouldBe(expected = 0.3)
        tenths.stepped(value = 0.7, count = -4).shouldBe(expected = 0.3)
        open.stepped(value = 5.0, count = 10).shouldBe(expected = 15.0)
    }

    test("keeps the decimals of a small step and of the start of the range") {
        val fine = NumberScale(range = 0.0..1.0, step = 0.00001)
        val shifted = NumberScale(range = 0.25..9.0, step = 0.5)
        val coarse = NumberScale(range = 0.0..1.0e9, step = 1.0e8)
        fine.stepped(value = 0.5, count = 1).shouldBe(expected = 0.50001)
        shifted.settled(value = 0.7).shouldBe(expected = 0.75)
        coarse.settled(value = 2.6e8).shouldBe(expected = 3.0e8)
    }

    test("starts from zero, or from the nearest end of the range, when there is no number") {
        open.stepped(value = null, count = 1).shouldBe(expected = 1.0)
        odd.stepped(value = null, count = 1).shouldBe(expected = 3.0)
        odd.stepped(value = null, count = -1).shouldBe(expected = 1.0)
    }

    test("refuses a step that is not positive and finite") {
        shouldThrow<IllegalArgumentException> { NumberScale(step = 0.0) }
        shouldThrow<IllegalArgumentException> { NumberScale(step = Double.POSITIVE_INFINITY) }
    }

    test("cannot step past an end of the range") {
        tenths.canStep(value = 1.0, count = 1) shouldBe false
        tenths.canStep(value = 1.0, count = -1) shouldBe true
        tenths.canStep(value = 0.0, count = -1) shouldBe false
        tenths.canStep(value = null, count = 1) shouldBe true
    }

    test("leaves a number alone while there is none to choose") {
        val empty = NumberScale(range = 0.0..-1.0)
        val unknown = NumberScale(range = Double.NaN..1.0)

        empty.settled(value = 5.0).shouldBe(expected = 5.0)
        empty.canStep(value = 5.0, count = 1) shouldBe false
        empty.canStep(value = null, count = 1) shouldBe false
        unknown.canStep(value = 5.0, count = -1) shouldBe false
    }

    test("starts at the beginning for a value that is no number and stays finite at the ends") {
        val scale = NumberScale(range = 1.0..Double.POSITIVE_INFINITY, step = 0.1)

        scale.stepped(value = Double.NaN, count = 1).shouldBe(expected = 1.1)
        scale.settled(value = Double.MAX_VALUE).shouldBe(expected = Double.MAX_VALUE)
        "${NumberScale(step = 1.0).settled(value = -0.2)}" shouldBe "0.0"
    }
})
