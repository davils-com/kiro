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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.number

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.number.internal.DecimalParser
import com.davils.kiro.translation.core.number.internal.Rounding
import com.davils.kore.core.ShortestDecimal
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.text.SafeText

/**
 * An exact decimal number, such as an amount of money or a measured value, for what a message shows.
 *
 * It has at most [Limits.MAX_DECIMAL_DIGITS] digits and keeps the zeros at its end, because `1.50` is shown otherwise
 * than `1.5` and some languages choose another plural form for it. So `1.5` and `1.50` are not equal, as with a
 * `BigDecimal`, but [compareTo] finds no difference between them.
 *
 * Immutable and thread-safe.
 *
 * @since 1.0.0
 */
public class Decimal internal constructor(
    internal val isNegative: Boolean,
    internal val digits: String,
    internal val scale: Int,
) : Comparable<Decimal> {
    internal val isZero: Boolean get() = digits.all { digit -> digit == '0' }

    private val isBelowZero: Boolean get() = isNegative && !isZero

    internal val integerDigits: String
        get() {
            val integer = digits.dropLast(scale)
            return integer.trimStart('0')
        }

    internal val fractionDigits: String get() = digits.padStart(length = scale, padChar = '0').takeLast(scale)

    internal fun shifted(places: Int): Decimal {
        val moved = scale - places
        if (moved >= 0) return Decimal(isNegative = isNegative, digits = digits, scale = moved)
        return Decimal(isNegative = isNegative, digits = digits + "0".repeat(-moved), scale = 0)
    }

    internal fun absolute(): Decimal = Decimal(isNegative = false, digits = digits, scale = scale)

    /**
     * Returns this number rounded to a number of digits after the point, filled with zeros when it has fewer.
     *
     * @param scale the digits after the point, from 0 to [Limits.MAX_DECIMAL_DIGITS].
     * @param mode how it is rounded.
     * @return the number with exactly [scale] digits after the point.
     * @throws IllegalArgumentException if [scale] is out of its bounds.
     * @since 1.0.0
     */
    public fun rounded(scale: Int, mode: RoundingMode = RoundingMode.HalfEven): Decimal {
        require(scale in 0..Limits.MAX_DECIMAL_DIGITS) { "The scale must lie within 0..${Limits.MAX_DECIMAL_DIGITS}" }
        return Rounding(mode = mode, increment = 1).round(number = this, scale = scale)
    }

    override fun compareTo(other: Decimal): Int {
        val common = maxOf(a = scale, b = other.scale)
        val mine = magnitudeAt(common)
        val theirs = other.magnitudeAt(common)
        val order = mine.length.compareTo(theirs.length).takeIf { found -> found != 0 } ?: mine.compareTo(theirs)
        val isLess = isBelowZero
        if (isLess != other.isBelowZero) return sideOf(isLess)
        return order * sideOf(isLess)
    }

    override fun equals(other: Any?): Boolean = other is Decimal && toString() == other.toString()

    override fun hashCode(): Int = toString().hashCode()

    override fun toString(): String {
        val sign = "-".takeIf { isNegative }.orEmpty()
        val fraction = fractionDigits.takeIf { digits -> digits.isNotEmpty() }?.let { digits -> ".$digits" }
        return sign + integerDigits.ifEmpty { "0" } + fraction.orEmpty()
    }

    private fun sideOf(isLess: Boolean): Int = when (isLess) {
        true -> -1
        false -> 1
    }

    private fun magnitudeAt(common: Int): String {
        val padded = digits + "0".repeat(common - scale)
        return padded.trimStart('0')
    }

    /**
     * Creates numbers.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Zero.
         *
         * @since 1.0.0
         */
        public val Zero: Decimal = Decimal(isNegative = false, digits = "0", scale = 0)

        /**
         * Returns a whole number.
         *
         * @param value the number.
         * @return the number as a [Decimal].
         * @since 1.0.0
         */
        public fun of(value: Long): Decimal = of(value.toString())

        /**
         * Returns the shortest decimal that names a floating-point number, such as `0.1` for `0.1`.
         *
         * @param value the number, finite and within the bounds of a [Decimal].
         * @return the number as a [Decimal].
         * @throws IllegalArgumentException if [value] is not finite or has too many digits.
         * @since 1.0.0
         */
        public fun of(value: Double): Decimal {
            require(value.isFinite()) { "A decimal is finite" }
            return of(ShortestDecimal.of(value).toString())
        }

        /**
         * Reads a number, such as `-12.50` or `1.5e3`.
         *
         * @param text the number with ASCII digits, a point and an optional exponent.
         * @return the number.
         * @throws IllegalArgumentException if [text] is no number or has too many digits.
         * @since 1.0.0
         */
        public fun of(text: String): Decimal =
            requireNotNull(ofOrNull(text)) { "${SafeText.quoted(text)} is no decimal number of this size" }

        /**
         * Reads a number, such as `-12.50` or `1.5e3`.
         *
         * @param text the number with ASCII digits, a point and an optional exponent.
         * @return the number, or `null` if [text] is no number or has too many digits.
         * @since 1.0.0
         */
        public fun ofOrNull(text: String): Decimal? = DecimalParser.parse(text)
    }
}
