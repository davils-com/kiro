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

package com.davils.kiro.ui.effects.ticker

import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SYMBOL: String = "KIRO"
private const val PRICE: Double = 1234.5
private const val RISE: Double = 0.0125
private const val FALL: Double = -0.008
private const val ONE: String = "1.00"

class TickerLogicTest : FunSpec({
    test("a change above zero rises, one below falls and zero is steady") {
        trendOf(change = RISE) shouldBe TickerTrend.Rising
        trendOf(change = FALL) shouldBe TickerTrend.Falling
        trendOf(change = 0.0) shouldBe TickerTrend.Steady
    }

    test("the digits of a text are found and every other character is left alone") {
        digitsOf("1,20%").joinToString(separator = " ") shouldBe "1 -1 2 0 -1"
        zeroOf("1,20%") shouldBe '0'
        zeroOf("up") shouldBe '0'
        zeroOf("\u0663\u0664") shouldBe '\u0660'
    }

    test("the price and the change are written with two decimals in the language of the theme") {
        val texts = TickerTexts(Theme.light().formats)
        texts.priceOf(PRICE) shouldBe "1,234.50"
        texts.priceOf(Double.NaN) shouldBe "0.00"
        texts.changeOf(RISE) shouldBe "+1.25%"
        texts.changeOf(FALL) shouldBe "-0.80%"
        texts.changeOf(0.0) shouldBe "0.00%"
    }

    test("prices that no market knows are written without an error") {
        val texts = TickerTexts(Theme.light().formats)
        val largest = texts.priceOf(Double.MAX_VALUE)
        largest shouldBe texts.priceOf(Double.MAX_VALUE / 2)
        texts.priceOf(-Double.MAX_VALUE) shouldBe "-$largest"
        texts.priceOf(Double.MIN_VALUE) shouldBe "0.00"
        texts.changeOf(Double.POSITIVE_INFINITY) shouldBe "0.00%"
    }

    test("a ticker says its symbol, its price and where the price went") {
        val texts = TickerTexts(Theme.light().formats)
        val spoken: (String?, TickerTrend) -> String = { change, trend ->
            texts.spoken(symbol = SYMBOL, price = ONE, change = change, trend = trend)
        }
        spoken("+1%", TickerTrend.Rising) shouldBe "KIRO: 1.00, up +1%"
        spoken("-1%", TickerTrend.Falling) shouldBe "KIRO: 1.00, down -1%"
        spoken("0%", TickerTrend.Steady) shouldBe "KIRO: 1.00, unchanged"
        spoken(null, TickerTrend.Steady) shouldBe "KIRO: 1.00"
    }

    test("the texts of two tickers are equal when their language is") {
        val formats = Theme.light().formats
        TickerTexts(formats) shouldBe TickerTexts(formats)
        TickerTexts(formats).hashCode() shouldBe TickerTexts(formats).hashCode()
        TickerTexts(formats) shouldNotBe Any()
    }
})
