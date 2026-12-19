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

package com.davils.kiro.translation.core.plural.internal

import com.davils.kiro.translation.core.number.Decimal

internal class PluralOperands(number: Decimal, exponent: Int) {
    private val integer: String = number.integerDigits

    private val fraction: String = number.fractionDigits

    private val shown: String = fraction.trimEnd('0')

    private val digits: Map<Char, String> = mapOf(
        'n' to integer,
        'i' to integer,
        'v' to fraction.length.toString(),
        'w' to shown.length.toString(),
        'f' to fraction,
        't' to shown,
        'c' to exponent.toString(),
        'e' to exponent.toString(),
    )

    val isWhole: Boolean = shown.isEmpty()

    fun digitsOf(operand: Char): String = digits.getValue(operand)
}
