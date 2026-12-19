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

import java.text.Normalizer

private const val INPUT: String = ".input"

private const val LOCAL: String = ".local"

private const val MATCH: String = ".match"

private const val OPEN: String = "{{"

private const val CLOSE: String = "}}"

private const val BACKSLASH: Char = '\\'

private const val ESCAPABLE: String = "\\{|}"

internal class MessageParser(private val cursor: MessageCursor) {
    private val expressions: ExpressionParser = ExpressionParser(cursor)

    fun parse(): ParsedMessage {
        val _ = cursor.skipOptional()
        val isComplex = cursor.current == '.' || cursor.startsWith(OPEN)
        if (isComplex) return complex()
        cursor.reset(0)
        val pattern = pattern(isQuoted = false)
        return single(declarations = emptyList(), pattern = pattern)
    }

    private fun complex(): ParsedMessage {
        val declarations = mutableListOf<Declaration>()
        while (cursor.startsWith(INPUT) || cursor.startsWith(LOCAL)) {
            declarations += declaration()
            val _ = cursor.skipOptional()
        }
        val isMatch = cursor.accept(MATCH)
        val message = complexBody(declarations = declarations, isMatch = isMatch)
        val _ = cursor.skipOptional()
        if (!cursor.isAtEnd) cursor.fail("Expected the end of the message")
        return message
    }

    private fun complexBody(declarations: List<Declaration>, isMatch: Boolean): ParsedMessage {
        if (isMatch) return matcher(declarations)
        return single(declarations = declarations, pattern = quoted())
    }

    private fun single(declarations: List<Declaration>, pattern: List<PatternPart>): ParsedMessage {
        val variant = Variant(keys = emptyList(), pattern = pattern, offset = 0)
        return ParsedMessage(declarations = declarations, selectors = emptyList(), variants = listOf(variant))
    }

    private fun declaration(): Declaration {
        if (cursor.accept(INPUT)) return input()
        cursor.expect(LOCAL)
        return local()
    }

    private fun input(): Declaration {
        val _ = cursor.skipOptional()
        val expression = expressions.expression()
        val variable = expression.operand as? Variable ?: cursor.fail("An .input declares a variable")
        return Declaration(variable = variable.name, isInput = true, expression = expression)
    }

    private fun local(): Declaration {
        cursor.skipRequired()
        val name = expressions.variable()
        val _ = cursor.skipOptional()
        cursor.expect("=")
        val _ = cursor.skipOptional()
        return Declaration(variable = name, isInput = false, expression = expressions.expression())
    }

    private fun matcher(declarations: List<Declaration>): ParsedMessage {
        val selectors = mutableListOf<String>()
        cursor.skipRequired()
        while (cursor.current == '$') {
            selectors += expressions.variable()
            cursor.skipRequired()
        }
        if (selectors.isEmpty()) cursor.fail("A .match needs a variable")
        val variants = mutableListOf<Variant>()
        while (!cursor.isAtEnd) {
            variants += variant()
            val _ = cursor.skipOptional()
        }
        if (variants.isEmpty()) cursor.fail("A .match needs a variant")
        return ParsedMessage(declarations = declarations, selectors = selectors, variants = variants)
    }

    private fun variant(): Variant {
        val start = cursor.position
        val keys = mutableListOf(key())
        var isSpaced = cursor.skipOptional()
        while (!cursor.startsWith(OPEN)) {
            if (!isSpaced) cursor.fail("Expected a space between two keys")
            keys += key()
            isSpaced = cursor.skipOptional()
        }
        return Variant(keys = keys, pattern = quoted(), offset = start)
    }

    private fun key(): VariantKey {
        if (cursor.accept("*")) return VariantKey(null)
        return VariantKey(Normalizer.normalize(expressions.literal().value, Normalizer.Form.NFC))
    }

    private fun quoted(): List<PatternPart> {
        cursor.expect(OPEN)
        val pattern = pattern(isQuoted = true)
        cursor.expect(CLOSE)
        return pattern
    }

    private fun pattern(isQuoted: Boolean): List<PatternPart> {
        val parts = mutableListOf<PatternPart>()
        val text = StringBuilder()
        while (!cursor.isAtEnd && !(isQuoted && cursor.startsWith(CLOSE))) {
            val character = cursor.current
            if (character == '{') {
                if (text.isNotEmpty()) parts += PatternPart.Text(text.toString())
                text.clear()
                parts += expressions.placeholder()
            }
            if (character != '{') text.append(character())
        }
        if (text.isNotEmpty()) parts += PatternPart.Text(text.toString())
        return parts
    }

    private fun character(): Char {
        val character = cursor.current
        if (character == '}' || character == '\u0000' || character == null) cursor.fail("Expected a text")
        cursor.advance()
        if (character != BACKSLASH) return character
        val escaped = cursor.current?.takeIf { next -> next in ESCAPABLE } ?: cursor.fail(MessageCursor.ESCAPES)
        cursor.advance()
        return escaped
    }
}
