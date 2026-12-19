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

package com.davils.kiro.translation.core.plural

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.plural.internal.PluralCondition
import com.davils.kiro.translation.core.plural.internal.PluralOperands
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableSet

/**
 * The plural rules of a language for counting or for ordering.
 *
 * Immutable and thread-safe.
 *
 * @since 1.0.0
 */
public class PluralRules private constructor(private val conditions: Map<PluralCategory, PluralCondition>) {
    /**
     * The categories the language knows, [PluralCategory.Other] always among them.
     *
     * @since 1.0.0
     */
    public val categories: Set<PluralCategory> = (conditions.keys + PluralCategory.Other).immutableSet()

    /**
     * Returns the category of a number as it is shown: `1` and `1.0` may belong to different ones.
     *
     * @param number the number, rounded to the digits it is shown with.
     * @return its category.
     * @since 1.0.0
     */
    public fun categoryOf(number: Decimal): PluralCategory = categoryOf(number = number, exponent = 0)

    internal fun categoryOf(number: Decimal, exponent: Int): PluralCategory {
        val operands = PluralOperands(number = number, exponent = exponent)
        val found = conditions.entries.firstOrNull { (_, condition) -> condition.matches(operands) }
        return found?.key ?: PluralCategory.Other
    }

    override fun toString(): String = "PluralRules(${categories.sorted().joinToString { category -> category.id }})"

    /**
     * Creates rules.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Reads the rules of CLDR.
         *
         * @param rules the condition of every category except `other`, such as `i = 1 and v = 0`.
         * @return the rules.
         * @throws IllegalArgumentException if a condition is not one of CLDR.
         * @since 1.0.0
         */
        @DavilsInternal
        public fun of(rules: Map<PluralCategory, String>): PluralRules =
            PluralRules(rules.mapValues { (_, condition) -> PluralCondition.parse(condition) })
    }
}
