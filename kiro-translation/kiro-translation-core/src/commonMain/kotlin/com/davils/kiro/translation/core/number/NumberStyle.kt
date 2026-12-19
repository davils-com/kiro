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

private const val DEFAULT_DIGITS: Int = 1

private val INCREMENTS: Set<Int> = setOf(1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500, 1000, 2000, 2500, 5000)

/**
 * How a number is shown. A digit count that is `null` comes from the language or the currency.
 *
 * The counts of significant digits go before those of the fraction.
 *
 * Immutable and thread-safe.
 *
 * @property minimumIntegerDigits the digits before the point that are filled with zeros.
 * @property minimumFractionDigits the digits after the point that are filled with zeros, or `null`.
 * @property maximumFractionDigits the digits after the point a number is rounded to, or `null`.
 * @property minimumSignificantDigits the significant digits that are filled with zeros, or `null`.
 * @property maximumSignificantDigits the significant digits a number is rounded to, or `null`.
 * @property grouping when the digits are grouped.
 * @property sign which numbers show their sign.
 * @property trailingZeros whether a fraction of zeros is shown.
 * @property rounding how a number is rounded.
 * @property increment the steps the last digit is rounded to, such as `5` with two digits for steps of `0.05`.
 * @throws IllegalArgumentException if a count is negative, beyond [Limits.MAX_DECIMAL_DIGITS] or below its minimum, or
 *   if [increment] is not 1, 2 or 5 or one of their multiples up to 5000 that CLDR knows.
 * @since 1.0.0
 */
public class NumberStyle(
    public val minimumIntegerDigits: Int = DEFAULT_DIGITS,
    public val minimumFractionDigits: Int? = null,
    public val maximumFractionDigits: Int? = null,
    public val minimumSignificantDigits: Int? = null,
    public val maximumSignificantDigits: Int? = null,
    public val grouping: Grouping = Grouping.Auto,
    public val sign: SignDisplay = SignDisplay.Auto,
    public val trailingZeros: TrailingZeros = TrailingZeros.Auto,
    public val rounding: RoundingMode = RoundingMode.HalfExpand,
    public val increment: Int = 1,
) {
    init {
        requireOrder(name = "fraction", minimum = minimumFractionDigits, maximum = maximumFractionDigits)
        requireOrder(name = "significant", minimum = minimumSignificantDigits, maximum = maximumSignificantDigits)
        require(minimumIntegerDigits in COUNTS) { "The integer digits must lie within $COUNTS" }
        require(minimumSignificantDigits != 0 && maximumSignificantDigits != 0) { "A number has a significant digit" }
        require(increment in INCREMENTS) { "The increment must be one of $INCREMENTS" }
    }

    override fun equals(other: Any?): Boolean = other is NumberStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "NumberStyle(${values().joinToString()})"

    private fun values(): List<Any?> = listOf(
        minimumIntegerDigits,
        minimumFractionDigits,
        maximumFractionDigits,
        minimumSignificantDigits,
        maximumSignificantDigits,
        grouping,
        sign,
        trailingZeros,
        rounding,
        increment,
    )

    private fun requireOrder(name: String, minimum: Int?, maximum: Int?) {
        val lowest = minimum ?: 0
        val highest = maximum ?: Limits.MAX_DECIMAL_DIGITS
        require(lowest in COUNTS && highest in COUNTS) { "The $name digits must lie within $COUNTS" }
        require(lowest <= highest) { "The fewest $name digits are more than the most" }
    }

    /**
     * Holds the usual styles.
     *
     * @since 1.0.0
     */
    public companion object {
        private val COUNTS: IntRange = 0..Limits.MAX_DECIMAL_DIGITS

        /**
         * The style of the language.
         *
         * @since 1.0.0
         */
        public val Default: NumberStyle = NumberStyle()

        /**
         * Whole numbers.
         *
         * @since 1.0.0
         */
        public val Integer: NumberStyle = NumberStyle(maximumFractionDigits = 0)
    }
}
