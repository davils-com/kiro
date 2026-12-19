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

/**
 * How an amount of money is shown.
 *
 * Immutable and thread-safe.
 *
 * @property display how the currency is written.
 * @property sign how a negative amount is written.
 * @property number how the number is shown; the currency gives the digits after the point where it names none.
 * @since 1.0.0
 */
public class CurrencyStyle(
    public val display: CurrencyDisplay = CurrencyDisplay.Symbol,
    public val sign: CurrencySign = CurrencySign.Standard,
    public val number: NumberStyle = NumberStyle.Default,
) {
    override fun equals(other: Any?): Boolean = other is CurrencyStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CurrencyStyle(display=$display, sign=$sign, number=$number)"

    private fun values(): List<Any> = listOf(display, sign, number)

    /**
     * Holds the usual style.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The symbol and the digits of the currency.
         *
         * @since 1.0.0
         */
        public val Default: CurrencyStyle = CurrencyStyle()
    }
}
