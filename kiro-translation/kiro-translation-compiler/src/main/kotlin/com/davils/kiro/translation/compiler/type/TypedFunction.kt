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

internal data class TypedFunction(
    val kind: FunctionKind,
    val options: Map<String, String> = emptyMap(),
    val offset: Long = 0L,
) {
    val type: ParameterType
        get() = when (kind) {
            FunctionKind.Text -> ParameterType.Text
            FunctionKind.Integer, FunctionKind.Offset, FunctionKind.Relative -> ParameterType.Whole
            FunctionKind.Number, FunctionKind.Percent, FunctionKind.Unit -> ParameterType.Number
            FunctionKind.Currency -> ParameterType.Number.takeIf { "currency" in options } ?: ParameterType.Amount
            FunctionKind.Date -> ParameterType.Date
            FunctionKind.Time -> ParameterType.Time
            FunctionKind.DateTime -> ParameterType.DateTime
            FunctionKind.Select -> ParameterType.Choice(valuesOf(options["values"].orEmpty()))
            FunctionKind.ItemList -> ParameterType.Items
        }

    companion object {
        fun valuesOf(text: String): List<String> = text.split(' ').filter(String::isNotEmpty)
    }
}
