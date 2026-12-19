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

import com.davils.kiro.translation.core.number.Decimal
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private const val DATE: String = "dddd-dd-dd"

private const val DATE_TIME: String = "dddd-dd-ddTdd:dd:dd"

internal object ConstantCheck {
    fun isValid(constant: TypedValue.Constant): Boolean {
        val value = constant.value
        val function = constant.function
        return when (function?.kind) {
            null, FunctionKind.Text -> true
            FunctionKind.Integer -> isInteger(value) || (function.offset == 0L).and(isNumber(value))
            FunctionKind.Offset, FunctionKind.Relative -> isInteger(value)
            FunctionKind.Number, FunctionKind.Percent, FunctionKind.Unit -> isNumber(value)
            FunctionKind.Currency -> "currency" in function.options && isNumber(value)
            FunctionKind.Date -> isDate(value)
            FunctionKind.DateTime -> isDateTime(value)
            FunctionKind.Time, FunctionKind.Select, FunctionKind.ItemList -> false
        }
    }

    private fun isDate(value: String): Boolean =
        isShaped(value = value, shape = DATE) && isParsed { LocalDate.parse(value) }

    private fun isDateTime(value: String): Boolean =
        isShaped(value = value, shape = DATE_TIME) && isParsed { LocalDateTime.parse(value) }

    fun isInteger(value: String): Boolean = value.toLongOrNull() != null

    private fun isNumber(value: String): Boolean = Decimal.ofOrNull(value) != null

    private fun isShaped(value: String, shape: String): Boolean {
        val shown = value.map { character -> 'd'.takeIf { character in '0'..'9' } ?: character }
        return shown.joinToString("") == shape
    }

    private fun isParsed(parse: () -> Any): Boolean = try {
        parse() != Unit
    } catch (_: IllegalArgumentException) {
        false
    }
}
