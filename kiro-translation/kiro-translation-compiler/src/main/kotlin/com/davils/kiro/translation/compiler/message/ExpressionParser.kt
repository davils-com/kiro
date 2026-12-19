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

private const val QUOTE: Char = '|'

private const val BACKSLASH: Char = '\\'

private const val ESCAPABLE: String = "\\{|}"

internal class ExpressionParser(private val cursor: MessageCursor) {
    fun placeholder(): PatternPart {
        val start = cursor.position
        cursor.expect("{")
        val _ = cursor.skipOptional()
        val isMarkup = cursor.current == '#' || cursor.current == '/'
        cursor.reset(start)
        if (isMarkup) return markup()
        return expression()
    }

    fun expression(): PatternPart.Expression {
        val start = cursor.position
        cursor.expect("{")
        val _ = cursor.skipOptional()
        val operand = operand()
        val isSpaced = cursor.skipOptional() || operand == null
        val isCalled = cursor.current == ':'
        if (isCalled && !isSpaced) cursor.fail("Expected a space before the function")
        val function = function()
        if (operand == null && function == null) cursor.fail("Expected a variable, a literal or a function")
        val isStillSpaced = isSpaced && !isCalled
        val isSeparated = cursor.skipOptional() || isStillSpaced
        attributes(isSeparated)
        cursor.expect("}")
        return PatternPart.Expression(operand = operand, function = function, offset = start)
    }

    fun variable(): String {
        cursor.expect("$")
        return cursor.name()
    }

    fun literal(): Literal {
        if (cursor.current == QUOTE) return quoted()
        val value = cursor.nameCharacters()
        if (value.isEmpty()) cursor.fail("Expected a literal")
        return Literal(value)
    }

    private fun operand(): Operand? {
        val next = cursor.current
        if (next == '$') return Variable(variable())
        return next?.takeIf { found -> found !in ":}@" }?.let { literal() }
    }

    private fun function(): FunctionCall? {
        if (!cursor.accept(":")) return null
        val name = identifier()
        return FunctionCall(name = name, options = options())
    }

    private fun identifier(): String {
        val name = cursor.name()
        if (!cursor.accept(":")) return name
        return "$name:${cursor.name()}"
    }

    private fun options(): Map<String, Operand> {
        val options = linkedMapOf<String, Operand>()
        while (true) {
            val before = cursor.position
            val isSpaced = cursor.skipOptional()
            if (cursor.isAtEnd || cursor.current in setOf('}', '@', '/')) {
                cursor.reset(before)
                return options
            }
            if (!isSpaced) cursor.fail("Expected a space before the option")
            val start = cursor.position
            val name = identifier()
            val _ = cursor.skipOptional()
            cursor.expect("=")
            val _ = cursor.skipOptional()
            val value = operand() ?: cursor.fail("Expected a value")
            if (options.put(name, value) != null) cursor.fail(DiagnosticCode.DuplicateOption, start, name)
        }
    }

    private fun attributes(isSpacedBefore: Boolean) {
        var isSpaced = isSpacedBefore
        while (cursor.current == '@') {
            if (!isSpaced) cursor.fail("Expected a space before the attribute")
            cursor.advance()
            val _ = identifier()
            val end = cursor.position
            isSpaced = cursor.skipOptional()
            val isAssigned = cursor.accept("=")
            if (isAssigned) {
                val _ = cursor.skipOptional()
                val _ = literal()
                isSpaced = cursor.skipOptional()
            }
            if (!isAssigned) cursor.reset(end)
            if (!isAssigned) isSpaced = cursor.skipOptional()
        }
    }

    private fun markup(): PatternPart.Markup {
        val start = cursor.position
        cursor.expect("{")
        val _ = cursor.skipOptional()
        val isOpen = cursor.accept("#")
        if (!isOpen) cursor.expect("/")
        val name = identifier()
        val _ = options()
        attributes(cursor.skipOptional())
        val _ = isOpen && cursor.accept("/")
        cursor.expect("}")
        return PatternPart.Markup(name = name, offset = start)
    }

    private fun quoted(): Literal {
        cursor.expect(QUOTE.toString())
        val value = StringBuilder()
        while (cursor.current != QUOTE) {
            val character = cursor.current?.takeIf { next -> next != '\u0000' } ?: cursor.fail("Expected |")
            cursor.advance()
            val isEscaped = character == BACKSLASH
            val escaped = cursor.current.takeIf { next -> isEscaped && next != null && next in ESCAPABLE }
            if (isEscaped && escaped == null) cursor.fail(MessageCursor.ESCAPES)
            if (isEscaped) cursor.advance()
            value.append(escaped ?: character)
        }
        cursor.advance()
        return Literal(value.toString())
    }
}
