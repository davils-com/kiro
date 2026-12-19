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

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.text.SafeText

private const val CODE_LENGTH: Int = 3

/**
 * An amount of money in one currency.
 *
 * Immutable and thread-safe.
 *
 * @property amount the amount.
 * @property currency the code of ISO 4217 in upper case, such as `EUR`.
 * @throws IllegalArgumentException if [currency] has not three upper-case letters.
 * @since 1.0.0
 */
public class Money(public val amount: Decimal, public val currency: String) {
    init {
        val isCode = currency.length == CODE_LENGTH && currency.all { letter -> letter in 'A'..'Z' }
        require(isCode) { "${SafeText.quoted(currency)} is no code of a currency" }
    }

    override fun equals(other: Any?): Boolean = other is Money && amount == other.amount && currency == other.currency

    override fun hashCode(): Int = (amount to currency).hashCode()

    override fun toString(): String = "$amount $currency"
}
