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

import com.davils.kiro.translation.compiler.Limits
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.message.Literal
import com.davils.kiro.translation.compiler.message.MessageReader
import com.davils.kiro.translation.compiler.message.Operand
import com.davils.kiro.translation.compiler.message.ParsedMessage
import com.davils.kiro.translation.compiler.message.PatternPart
import com.davils.kiro.translation.compiler.message.Variable
import com.davils.kiro.translation.compiler.message.Variant
import com.davils.kiro.translation.compiler.message.VariantKey
import com.davils.kiro.translation.compiler.source.SourceText

internal class MessageTyping(
    private val source: SourceText,
    private val signature: List<Parameter>?,
    private val diagnostics: Diagnostics,
) {
    private val declared: MutableMap<String, TypedValue> = linkedMapOf()

    private val uses: MutableMap<String, MutableList<TypedFunction>> = linkedMapOf()

    private var isValid: Boolean = true

    private var position: Int = 0

    private val functions: FunctionTyping = FunctionTyping { code, detail -> report(code, detail) }

    fun typed(): TypedMessage? {
        checkCharacters()
        val reading = MessageReader.read(source.text)
        reading.problems.forEach { problem ->
            reportAt(
                code = problem.code,
                offset = problem.offset,
                detail = problem.text,
            )
        }
        val message = reading.message?.takeIf { reading.problems.isEmpty() } ?: return null
        checkSize(message)
        message.declarations.forEach { declaration ->
            valueOf(declaration.expression)?.let { value -> declared[declaration.variable] = value }
        }
        val variants = message.variants.map(::variantOf)
        val selectors = message.selectors.mapNotNull(::selectorOf)
        val parameters = parametersOf()
        val typed = TypedMessage(
            source = source,
            parameters = parameters,
            selectors = selectors,
            variants = variants,
        )
        return typed.takeIf { isValid }
    }

    private fun checkCharacters() {
        source.text.forEachIndexed { offset, character ->
            val isHidden = character.category in HIDDEN && character !in ALLOWED
            if (isHidden) reportAt(DiagnosticCode.TextControl, offset, "U+%04X".format(character.code))
        }
    }

    private fun checkSize(message: ParsedMessage) {
        val isLarge = message.selectors.size > Limits.MAX_SELECTORS || message.variants.size > Limits.MAX_VARIANTS
        val sizes = "at most ${Limits.MAX_SELECTORS} selectors and ${Limits.MAX_VARIANTS} variants"
        if (isLarge) reportAt(code = DiagnosticCode.FileLimit, offset = 0, detail = sizes)
    }

    private fun variantOf(variant: Variant): TypedVariant {
        val parts = variant.pattern.mapNotNull(::partOf)
        return TypedVariant(keys = variant.keys.map(VariantKey::value), parts = parts, offset = variant.offset)
    }

    private fun partOf(part: PatternPart): TypedPart? = when (part) {
        is PatternPart.Text -> {
            TypedPart.Text(part.value)
        }

        is PatternPart.Expression -> {
            valueOf(part)?.let(::shown)
        }

        is PatternPart.Markup -> {
            reportAt(code = DiagnosticCode.MessageMarkup, offset = part.offset, detail = part.name)
            null
        }
    }

    private fun shown(value: TypedValue): TypedPart? {
        val isShown = value.function?.kind != FunctionKind.Select
        if (!isShown) report(DiagnosticCode.FunctionOperand, "a :kiro:select chooses a variant and shows no text")
        return TypedPart.Value(value).takeIf { isShown }
    }

    private fun selectorOf(name: String): TypedValue? {
        val value = declared[name] ?: return null
        val isSelector = TypeRules.isSelector(value.function)
        if (!isSelector) reportAt(DiagnosticCode.FunctionOperand, 0, "\$$name cannot choose a variant")
        return value.takeIf { isSelector }
    }

    private fun valueOf(expression: PatternPart.Expression): TypedValue? {
        position = expression.offset
        val base = baseOf(expression.operand)
        if (base == null) report(DiagnosticCode.FunctionOperand, "${nameOf(expression)} needs a value")
        val call = expression.function
        val function = call?.let { found -> functions.typed(call = found, base = base?.function) }
        val isKnown = call == null || function != null
        return base?.takeIf { isKnown }?.let { found -> annotated(found, function = function ?: found.function) }
    }

    private fun annotated(base: TypedValue, function: TypedFunction?): TypedValue? = when (base) {
        is TypedValue.Argument -> {
            val known = uses.getOrPut(base.name) { mutableListOf() }
            if (function != null) known += function
            base.copy(function = function)
        }

        is TypedValue.Constant -> {
            val constant = base.copy(function = function)
            val isRight = ConstantCheck.isValid(constant)
            if (!isRight) {
                report(
                    DiagnosticCode.FunctionOperand,
                    "${base.value} is no value for :${function.idOrText()}",
                )
            }
            constant.takeIf { isRight }
        }
    }

    private fun nameOf(expression: PatternPart.Expression): String {
        val name = expression.function?.name
        return ":${name.orEmpty()}"
    }

    private fun TypedFunction?.idOrText(): String = (this?.kind ?: FunctionKind.Text).id

    private fun baseOf(operand: Operand?): TypedValue? = when (operand) {
        is Variable -> declared[operand.name] ?: argumentOf(operand.name)
        is Literal -> TypedValue.Constant(value = operand.value, function = null)
        null -> null
    }

    private fun argumentOf(name: String): TypedValue {
        val known = signature?.firstOrNull { parameter -> parameter.name == name }
        if (signature != null && known == null) report(DiagnosticCode.PlaceholderUnknown, "\$$name")
        if (!KotlinNames.isKey(name)) report(DiagnosticCode.KeyInvalid, "\$$name")
        return TypedValue.Argument(name = name, function = known?.function)
    }

    private fun parametersOf(): List<Parameter> {
        val inferred = uses.map { (name, functions) -> parameterOf(name, functions) }
        val isLarge = inferred.size > Limits.MAX_PARAMETERS
        if (isLarge) reportAt(DiagnosticCode.FileLimit, 0, "a message has at most ${Limits.MAX_PARAMETERS} variables")
        val names = inferred.map(Parameter::kotlinName)
        if (names.toSet().size != names.size) reportAt(DiagnosticCode.KeyCollision, 0, names.joinToString())
        val missing = signature.orEmpty().filter { parameter -> parameter.name !in uses }
        missing.forEach { parameter -> reportAt(DiagnosticCode.PlaceholderMissing, 0, "\$${parameter.name}") }
        return signature ?: inferred
    }

    private fun parameterOf(name: String, functions: List<TypedFunction>): Parameter {
        val known = signature?.firstOrNull { parameter -> parameter.name == name }
        val type = known?.type ?: TypeRules.unified(functions.map(TypedFunction::type).toSet())
        val foreign = functions.filterNot { function -> type != null && TypeRules.accepts(type, function) }
        val code = DiagnosticCode.PlaceholderType.takeIf { signature != null } ?: DiagnosticCode.FunctionOperand
        val kinds = foreign.map { function -> ":${function.kind.id}" }.distinct()
        if (kinds.isNotEmpty()) reportAt(code = code, offset = 0, detail = "\$$name with ${kinds.joinToString()}")
        return Parameter(name = name, type = type ?: ParameterType.Text, function = functions.firstOrNull())
    }

    private fun report(code: DiagnosticCode, detail: String) {
        reportAt(code = code, offset = position, detail = detail)
    }

    private fun reportAt(code: DiagnosticCode, offset: Int, detail: String) {
        isValid = false
        diagnostics.report(code = code, place = source.placeOf(offset), detail = "${source.key}: $detail")
    }

    private companion object {
        private val HIDDEN: Set<CharCategory> = setOf(
            CharCategory.CONTROL,
            CharCategory.FORMAT,
            CharCategory.LINE_SEPARATOR,
            CharCategory.PARAGRAPH_SEPARATOR,
            CharCategory.PRIVATE_USE,
        )

        private const val ALLOWED: String = "\n\t\u00AD\u200B\u200C\u200D\u2060"
    }
}
