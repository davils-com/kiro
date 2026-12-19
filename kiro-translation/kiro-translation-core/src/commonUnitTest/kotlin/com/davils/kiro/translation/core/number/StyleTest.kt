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

import com.davils.kiro.translation.core.fixture.Offered
import com.davils.kiro.translation.core.format.Formats
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private val STYLED: List<Triple<String, NumberStyle, String>> = listOf(
    Triple("5", NumberStyle(minimumIntegerDigits = 3), "005"),
    Triple("5", NumberStyle(minimumFractionDigits = 2), "5,00"),
    Triple("5.125", NumberStyle(maximumFractionDigits = 2), "5,13"),
    Triple("5.12", NumberStyle(maximumFractionDigits = 2, increment = 5), "5,1"),
    Triple("5.13", NumberStyle(maximumFractionDigits = 2, increment = 5), "5,15"),
    Triple("1234.5", NumberStyle(maximumSignificantDigits = 2), "1.200"),
    Triple("5", NumberStyle(minimumSignificantDigits = 3), "5,00"),
    Triple("0.0012345", NumberStyle(maximumSignificantDigits = 2), "0,0012"),
    Triple("0.999", NumberStyle(minimumSignificantDigits = 2, maximumSignificantDigits = 2), "1,0"),
    Triple("1234", NumberStyle(grouping = Grouping.Never), "1234"),
    Triple("1234", NumberStyle(grouping = Grouping.Min2), "1234"),
    Triple("12345", NumberStyle(grouping = Grouping.Min2), "12.345"),
    Triple("1234", NumberStyle(grouping = Grouping.Always), "1.234"),
    Triple("5", NumberStyle(sign = SignDisplay.Always), "+5"),
    Triple("0", NumberStyle(sign = SignDisplay.ExceptZero), "0"),
    Triple("-0", NumberStyle(), "-0"),
    Triple("-0", NumberStyle(sign = SignDisplay.Negative), "0"),
    Triple("-5", NumberStyle(sign = SignDisplay.Never), "5"),
    Triple("5.00", NumberStyle(minimumFractionDigits = 2, trailingZeros = TrailingZeros.StripIfInteger), "5"),
    Triple("5.5", NumberStyle(minimumFractionDigits = 2, trailingZeros = TrailingZeros.StripIfInteger), "5,50"),
)

class StyleTest : FunSpec({
    test("a number is shown as its style says") {
        val formats = Formats(Offered.German)
        STYLED.forEach { (number, style, shown) -> formats.number(Decimal.of(number), style) shouldBe shown }
    }

    test("a style that contradicts itself is refused") {
        shouldThrow<IllegalArgumentException> { NumberStyle(minimumFractionDigits = 3, maximumFractionDigits = 2) }
        shouldThrow<IllegalArgumentException> { NumberStyle(minimumIntegerDigits = -1) }
        shouldThrow<IllegalArgumentException> { NumberStyle(maximumSignificantDigits = 0) }
        shouldThrow<IllegalArgumentException> { NumberStyle(increment = 3) }
        shouldThrow<IllegalArgumentException> { Money(amount = Decimal.Zero, currency = "eur") }
    }

    test("styles and amounts are values") {
        NumberStyle(increment = 5) shouldBe NumberStyle(increment = 5)
        NumberStyle.Integer shouldNotBe NumberStyle.Default
        NumberStyle.Integer.hashCode() shouldBe NumberStyle(maximumFractionDigits = 0).hashCode()
        CurrencyStyle() shouldBe CurrencyStyle.Default
        CurrencyStyle().hashCode() shouldBe CurrencyStyle.Default.hashCode()
        "${CurrencyStyle(display = CurrencyDisplay.Code)}".startsWith("CurrencyStyle(display=Code") shouldBe true
        val (first, second) = List(size = 2) { Money(amount = Decimal.of("12.50"), currency = "EUR") }
        first shouldBe second
        first.hashCode() shouldBe second.hashCode()
        "$first" shouldBe "12.50 EUR"
    }
})
