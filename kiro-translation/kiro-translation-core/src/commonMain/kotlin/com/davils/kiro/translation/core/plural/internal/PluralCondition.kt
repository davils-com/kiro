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

package com.davils.kiro.translation.core.plural.internal

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.text.SafeText

private const val OPERANDS: String = "nivwftce"

private const val RANGE: String = ".."

internal class PluralCondition(private val alternatives: List<List<PluralRelation>>) {
    fun matches(operands: PluralOperands): Boolean =
        alternatives.any { relations -> relations.all { relation -> relation.matches(operands) } }

    companion object {
        fun parse(text: String): PluralCondition {
            val alternatives = text.split(" or ").map { alternative -> relationsOf(alternative) }
            return PluralCondition(alternatives)
        }

        private fun relationsOf(text: String): List<PluralRelation> =
            text.split(" and ").map { relation -> relationOf(relation.trim()) }

        private fun relationOf(text: String): PluralRelation {
            val isNegated = "!=" in text
            val sign = "!=".takeIf { isNegated } ?: "="
            val (left, right) = partsOf(text = text, separator = sign)
            val operand = left.first()
            require(operand in OPERANDS) { "${SafeText.quoted(text)} is no relation of a plural rule" }
            val modulus = left.substringAfter(delimiter = "%", missingDelimiterValue = "").trim()
            val ranges = right.split(',').map { range -> rangeOf(range.trim()) }
            return PluralRelation(
                operand = operand,
                modulus = modulus.ifEmpty { null }?.let(::numberOf),
                isNegated = isNegated,
                ranges = ranges,
            )
        }

        private fun partsOf(text: String, separator: String): Pair<String, String> {
            val parts = text.split(separator).map(String::trim)
            require(parts.size == 2 && parts.none(String::isEmpty)) {
                "${SafeText.quoted(text)} is no relation of a plural rule"
            }
            return parts.first() to parts.last()
        }

        private fun rangeOf(text: String): LongRange {
            val start = text.substringBefore(RANGE)
            val end = text.substringAfter(delimiter = RANGE, missingDelimiterValue = start)
            return numberOf(start)..numberOf(end)
        }

        private fun numberOf(text: String): Long =
            requireNotNull(text.toLongOrNull()) { "${SafeText.quoted(text)} is no number of a plural rule" }
    }
}
