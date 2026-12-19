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

package com.davils.kiro.translation.compiler.check

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.diagnostic.Place
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.compiler.type.FunctionKind
import com.davils.kiro.translation.compiler.type.ParameterType
import com.davils.kiro.translation.compiler.type.TypeRules
import com.davils.kiro.translation.compiler.type.TypedFunction
import com.davils.kiro.translation.compiler.type.TypedMessage
import com.davils.kiro.translation.compiler.type.TypedValue
import com.davils.kiro.translation.compiler.type.TypedVariant
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.plural.PluralCategory
import com.davils.kiro.translation.core.plural.PluralRules

private const val SAMPLED: Long = 1_000L

internal class VariantCheck(private val language: TargetLanguage, private val diagnostics: Diagnostics) {
    fun check(message: TypedMessage): Boolean {
        val results = message.selectors.mapIndexed { index, selector ->
            checkSelector(message = message, index = index, selector = selector)
        }
        return results.all { isValid -> isValid }
    }

    private fun checkSelector(message: TypedMessage, index: Int, selector: TypedValue): Boolean {
        val function = requireNotNull(selector.function) { "A selector has a function" }
        val unreachable = message.variants.filterNot { variant ->
            variant.keys[index]?.let { key -> isReachable(key = key, function = function) } ?: true
        }
        unreachable.forEach { variant ->
            val detail = "${variant.keys[index]} in $language"
            report(DiagnosticCode.VariantUnreachable, placeOf(message, variant), "${message.source.key}: $detail")
        }
        val keys = message.variants.mapNotNull { variant -> variant.keys[index] }.toSet()
        val isOpen = selector is TypedValue.Argument
        val missing = missingOf(keys = keys, function = function).filter { isOpen }
        val place = placeOf(message, message.variants.last())
        missing.forEach { category ->
            report(DiagnosticCode.PluralMissing, place, "${message.source.key}: ${category.id} in $language")
        }
        return unreachable.isEmpty() && missing.isEmpty()
    }

    private fun isReachable(key: String, function: TypedFunction): Boolean {
        val choice = function.type as? ParameterType.Choice
        val isChosen = choice != null && key in choice.values
        val isCounted = TypeRules.isPlural(function) && (isNumber(key, function) || key in categoriesOf(function))
        return function.kind == FunctionKind.Text || isChosen || isCounted
    }

    private fun isNumber(key: String, function: TypedFunction): Boolean {
        if (function.kind == FunctionKind.Integer) return key.toLongOrNull()?.toString() == key
        return Decimal.ofOrNull(key) != null
    }

    private fun categoriesOf(function: TypedFunction): Set<String> {
        val categories = rulesOf(function)?.categories.orEmpty()
        return categories.map(PluralCategory::id).toSet()
    }

    private fun rulesOf(function: TypedFunction): PluralRules? {
        val select = function.options["select"]
        val rules = language.ordinals.takeIf { select == "ordinal" } ?: language.cardinals
        return rules.takeIf { select != "exact" }
    }

    private fun missingOf(keys: Set<String>, function: TypedFunction): List<PluralCategory> {
        val isPlural = TypeRules.isPlural(function)
        val rules = rulesOf(function)?.takeIf { isPlural && keys.isNotEmpty() } ?: return emptyList()
        val wanted = rules.categories - PluralCategory.Other
        val isWhole = function.kind == FunctionKind.Integer
        val open = wanted.filterNot { category -> category.id in keys }
        return open.filterNot { category -> isWhole && isCovered(category, rules, keys) }.sorted()
    }

    private fun isCovered(category: PluralCategory, rules: PluralRules, keys: Set<String>): Boolean {
        val members = (0L..SAMPLED).filter { number -> rules.categoryOf(Decimal.of(number)) == category }
        return members.isNotEmpty() && members.all { number -> number.toString() in keys }
    }

    private fun placeOf(message: TypedMessage, variant: TypedVariant): Place = message.source.placeOf(variant.offset)

    private fun report(code: DiagnosticCode, place: Place, detail: String) {
        diagnostics.report(code = code, place = place, detail = detail)
    }
}
