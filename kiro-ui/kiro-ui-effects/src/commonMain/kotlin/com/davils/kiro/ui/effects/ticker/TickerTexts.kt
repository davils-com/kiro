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

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.number.SignDisplay
import com.davils.kiro.ui.effects.texts.EffectsTexts
import kotlin.math.abs

private const val FRACTION_DIGITS: Int = 2
private const val LEAST: Double = 1e-9
private const val MOST: Double = 1e15

private val priceStyle: NumberStyle = NumberStyle(
    minimumFractionDigits = FRACTION_DIGITS,
    maximumFractionDigits = FRACTION_DIGITS,
)

private val changeStyle: NumberStyle = NumberStyle(
    minimumFractionDigits = FRACTION_DIGITS,
    maximumFractionDigits = FRACTION_DIGITS,
    sign = SignDisplay.ExceptZero,
)

internal class TickerTexts(private val formats: Formats) {
    fun priceOf(price: Double): String = formats.number(decimalOf(price), priceStyle)

    fun changeOf(change: Double): String = formats.percent(decimalOf(change), changeStyle)

    fun spoken(symbol: String, price: String, change: String?, trend: TickerTrend): String {
        val texts = EffectsTexts.ticker
        if (change == null) return texts.price(symbol = symbol, price = price).text(formats)
        val message = when (trend) {
            TickerTrend.Rising -> texts.rising(symbol = symbol, price = price, change = change)
            TickerTrend.Falling -> texts.falling(symbol = symbol, price = price, change = change)
            TickerTrend.Steady -> texts.steady(symbol = symbol, price = price)
        }
        return message.text(formats)
    }

    override fun equals(other: Any?): Boolean = other is TickerTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}

private fun decimalOf(value: Double): Decimal {
    val isShown = value.isFinite() && abs(value) >= LEAST
    val shown = value.takeIf { isShown } ?: 0.0
    return Decimal.of(shown.coerceIn(minimumValue = -MOST, maximumValue = MOST))
}
