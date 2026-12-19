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

package com.davils.kiro.translation.compiler.type

internal object TypeRules {
    private val numeric: Set<ParameterType> = setOf(ParameterType.Whole, ParameterType.Number)

    private val temporal: Set<ParameterType> = setOf(ParameterType.Date, ParameterType.Time, ParameterType.DateTime)

    private val plural: Set<FunctionKind> = setOf(FunctionKind.Integer, FunctionKind.Number, FunctionKind.Percent)

    private val selecting: Set<FunctionKind> = plural + setOf(FunctionKind.Text, FunctionKind.Select)

    fun unified(types: Set<ParameterType>): ParameterType? {
        if (types.size <= 1) return types.firstOrNull() ?: ParameterType.Text
        val number = ParameterType.Number.takeIf { numeric.containsAll(types) }
        return number ?: ParameterType.DateTime.takeIf { temporal.containsAll(types) }
    }

    fun accepts(type: ParameterType, function: TypedFunction): Boolean {
        val isRounded = function.kind == FunctionKind.Integer && function.offset == 0L
        val rounded = setOf(ParameterType.Whole).takeIf { isRounded }
        val also = mapOf(
            ParameterType.Whole to numeric,
            ParameterType.DateTime to temporal,
            ParameterType.Number to rounded,
        )
        return function.type == type || function.type in also[type].orEmpty()
    }

    fun isPlural(function: TypedFunction?): Boolean = function?.kind in plural

    fun isSelector(function: TypedFunction?): Boolean = function?.kind in selecting
}
