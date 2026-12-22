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

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.message.FunctionCall
import com.davils.kiro.translation.compiler.message.Literal

private const val FRACTION: String = "maximumFractionDigits"

internal class FunctionTyping(private val report: (code: DiagnosticCode, detail: String) -> Unit) {
    fun typed(call: FunctionCall, base: TypedFunction?): TypedFunction? {
        val kind = FunctionKind.entries.firstOrNull { found -> found.id == call.name }
        if (kind == null) report(DiagnosticCode.FunctionUnknown, ":${call.name}")
        val options = kind?.let { found -> optionsOf(found, call) } ?: return null
        val inherited = base?.options.orEmpty().filterKeys { name -> name in OptionRules.namesOf(kind) }
        val isRounded = base?.kind == FunctionKind.Integer && kind == FunctionKind.Number
        val whole = mapOf(FRACTION to "0").takeIf { isRounded && options.keys.none { name -> name.endsWith("Digits") } }
        val all = inherited + options + whole.orEmpty()
        val missing = OptionRules.requiredOf(kind)?.takeUnless { name -> name in all }
        if (missing != null) report(DiagnosticCode.OptionInvalid, ":${call.name} needs the option $missing")
        val conflict = OptionRules.conflictOf(all)
        if (conflict != null) report(DiagnosticCode.OptionInvalid, ":${call.name} $conflict")
        val function = TypedFunction(kind = kind, options = all, offset = base?.offset ?: 0L)
        val typed = function.takeIf { missing == null && conflict == null }
        return typed?.let { found -> shifted(function = found, base = base) }
    }

    private fun shifted(function: TypedFunction, base: TypedFunction?): TypedFunction? {
        if (function.kind != FunctionKind.Offset) return function
        val kinds = setOf(FunctionKind.Integer, FunctionKind.Number, FunctionKind.Offset)
        val isWhole = base == null || base.kind in kinds
        if (!isWhole) report(DiagnosticCode.FunctionOperand, ":offset needs a whole number")
        val change = amountOf(function, "add") - amountOf(function, "subtract")
        val known = OptionRules.namesOf(FunctionKind.Integer)
        val options = base?.options.orEmpty().filterKeys { name -> name in known }
        val shifted = TypedFunction(kind = FunctionKind.Integer, options = options, offset = function.offset + change)
        return shifted.takeIf { isWhole }
    }

    private fun amountOf(function: TypedFunction, name: String): Long = function.options[name]?.toLong() ?: 0L

    private fun optionsOf(kind: FunctionKind, call: FunctionCall): Map<String, String>? {
        val values = call.options.map { (name, operand) ->
            val value = (operand as? Literal)?.value
            name to valueOf(kind = kind, name = name, value = value)
        }
        val valid = values.mapNotNull { (name, value) -> value?.let { found -> name to found } }
        return valid.toMap().takeIf { valid.size == values.size }
    }

    private fun valueOf(kind: FunctionKind, name: String, value: String?): String? {
        val rule = OptionRules.ruleOf(kind = kind, option = name)
        if (rule == null) report(DiagnosticCode.OptionUnknown, ":${kind.id} $name")
        val isValid = value != null && rule?.invoke(value) == true
        if (rule != null && !isValid) {
            report(
                DiagnosticCode.OptionInvalid,
                ":${kind.id} $name=${value ?: "a variable, Kiro needs the value itself"}",
            )
        }
        return value.takeIf { isValid }
    }
}
