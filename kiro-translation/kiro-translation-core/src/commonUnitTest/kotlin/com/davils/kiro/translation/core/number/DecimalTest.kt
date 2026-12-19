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

package com.davils.kiro.translation.core.number

import com.davils.kiro.translation.core.Limits
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeEqualComparingTo
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val TENTH: Double = 0.1

private const val FRACTION: Int = 3

private val READ: Map<String, String> = mapOf(
    "007" to "7",
    "-12.50" to "-12.50",
    "1.5e3" to "1500",
    "1.5E-3" to "0.0015",
    "1e+2" to "100",
    "-0" to "-0",
    "0.00" to "0.00",
    "12345678901234567890.1" to "12345678901234567890.1",
)

private val REFUSED: List<String> =
    listOf("", "-", ".5", "5.", "1,5", "1e", "1e99999", "0x1", "١", " 1", "1e200", "1e-200", "NaN", "1.5.2")

private val ROUNDED: Map<RoundingMode, List<String>> = mapOf(
    RoundingMode.Ceil to listOf("2", "2", "3", "-1", "-2"),
    RoundingMode.Floor to listOf("1", "1", "2", "-2", "-3"),
    RoundingMode.Expand to listOf("2", "2", "3", "-2", "-3"),
    RoundingMode.Trunc to listOf("1", "1", "2", "-1", "-2"),
    RoundingMode.HalfCeil to listOf("1", "2", "3", "-1", "-2"),
    RoundingMode.HalfFloor to listOf("1", "1", "2", "-2", "-3"),
    RoundingMode.HalfExpand to listOf("1", "2", "3", "-2", "-3"),
    RoundingMode.HalfTrunc to listOf("1", "1", "2", "-1", "-2"),
    RoundingMode.HalfEven to listOf("1", "2", "2", "-2", "-2"),
)

class DecimalTest : FunSpec({
    test("a number is read exactly and written without an exponent") {
        READ.forEach { (text, shown) -> "${Decimal.of(text)}" shouldBe shown }
        "${Decimal.of(Long.MIN_VALUE)}" shouldBe "${Long.MIN_VALUE}"
        "${Decimal.of(TENTH)}" shouldBe "0.1"
    }

    test("what is no number or has too many digits is refused") {
        REFUSED.forEach { text -> Decimal.ofOrNull(text) shouldBe null }
        Decimal.ofOrNull("9".repeat(Limits.MAX_DECIMAL_DIGITS + 1)) shouldBe null
        shouldThrow<IllegalArgumentException> { Decimal.of("no number") }
        shouldThrow<IllegalArgumentException> { Decimal.of(Double.NaN) }
        shouldThrow<IllegalArgumentException> { Decimal.Zero.rounded(scale = -1) }
    }

    test("every mode rounds a half and what lies beside it as it says") {
        val numbers = listOf("1.2", "1.5", "2.5", "-1.5", "-2.5").map(Decimal::of)
        ROUNDED.forEach { (mode, expected) ->
            numbers.map { number -> "${number.rounded(scale = 0, mode = mode)}" } shouldBe expected
        }
    }

    test("a number is filled with zeros and carries over") {
        "${Decimal.of("9.999").rounded(2)}" shouldBe "10.00"
        "${Decimal.of("1.5").rounded(FRACTION)}" shouldBe "1.500"
        "${Decimal.of("0.004").rounded(2)}" shouldBe "0.00"
    }

    test("numbers are ordered by their value, but equal only with the same digits") {
        Decimal.of("1.5") shouldBeEqualComparingTo Decimal.of("1.50")
        Decimal.of("1.5") shouldNotBe Decimal.of("1.50")
        Decimal.of("-0") shouldBeEqualComparingTo Decimal.Zero
        Decimal.of("-2") shouldBeLessThan Decimal.of("-1")
        Decimal.of("10") shouldBeGreaterThan Decimal.of("9.99")
        Decimal.of("1") shouldBeGreaterThan Decimal.of("-1")
        Decimal.of("-1") shouldBeLessThan Decimal.of("1")
        Decimal.of("1.5").hashCode() shouldBe Decimal.of("1.5").hashCode()
    }
})
