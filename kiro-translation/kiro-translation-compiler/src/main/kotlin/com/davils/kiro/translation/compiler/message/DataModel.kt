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

package com.davils.kiro.translation.compiler.message

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode

internal object DataModel {
    fun problemsOf(message: ParsedMessage): List<MessageProblem> =
        duplicateDeclarations(message) + unannotatedSelectors(message) + variantProblems(message)

    private fun duplicateDeclarations(message: ParsedMessage): List<MessageProblem> {
        val known = mutableSetOf<String>()
        return message.declarations.mapNotNull { declaration ->
            val expression = declaration.expression
            val used = variablesOf(expression).filterNot { name -> declaration.isInput && name == declaration.variable }
            val isOwnOption = declaration.variable in variablesOf(expression.copy(operand = null))
            val isOwnValue = !declaration.isInput && Variable(declaration.variable) == expression.operand
            val isKnown = declaration.variable in known
            known += used + declaration.variable
            val problem = MessageProblem(DiagnosticCode.DuplicateDeclaration, expression.offset, declaration.variable)
            problem.takeIf { isKnown || isOwnOption || isOwnValue }
        }
    }

    private fun variablesOf(expression: PatternPart.Expression): List<String> {
        val options = expression.function?.options.orEmpty()
        val operands = options.values + expression.operand
        return operands.filterIsInstance<Variable>().map(Variable::name)
    }

    private fun unannotatedSelectors(message: ParsedMessage): List<MessageProblem> {
        val declarations = message.declarations.associateBy(Declaration::variable)
        return message.selectors.filterNot { name -> isAnnotated(name, declarations) }.map { name ->
            MessageProblem(DiagnosticCode.SelectorWithoutFunction, 0, name)
        }
    }

    private fun isAnnotated(name: String, declarations: Map<String, Declaration>): Boolean {
        val expression = declarations[name]?.expression
        val source = (expression?.operand as? Variable)?.takeIf { found -> found.name != name }
        val isInherited = source != null && isAnnotated(source.name, declarations - name)
        return expression?.function != null || isInherited
    }

    private fun variantProblems(message: ParsedMessage): List<MessageProblem> {
        if (message.selectors.isEmpty()) return emptyList()
        val uneven = message.variants.filter { variant -> variant.keys.size != message.selectors.size }
        val seen = mutableSetOf<List<VariantKey>>()
        val repeated = message.variants.filterNot { variant -> seen.add(variant.keys) }
        val hasFallback = message.variants.any { variant -> variant.keys.all { key -> key.value == null } }
        val missing = MessageProblem(DiagnosticCode.FallbackVariantMissing, 0, "*").takeUnless { hasFallback }
        return uneven.map { variant -> problemOf(DiagnosticCode.VariantKeys, variant) } +
            repeated.map { variant -> problemOf(DiagnosticCode.DuplicateVariant, variant) } +
            listOfNotNull(missing)
    }

    private fun problemOf(code: DiagnosticCode, variant: Variant): MessageProblem {
        val keys = variant.keys.joinToString(" ") { key -> key.value ?: "*" }
        return MessageProblem(code = code, offset = variant.offset, text = keys)
    }
}
