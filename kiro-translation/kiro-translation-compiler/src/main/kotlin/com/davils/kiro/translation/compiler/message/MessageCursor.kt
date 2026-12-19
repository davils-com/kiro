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
import java.text.Normalizer

internal class MessageCursor(val text: String) {
    var position: Int = 0
        private set

    var problem: MessageProblem? = null
        private set

    val current: Char? get() = text.getOrNull(position)

    val isAtEnd: Boolean get() = position >= text.length

    fun startsWith(token: String): Boolean = text.startsWith(prefix = token, startIndex = position)

    fun advance(count: Int = 1) {
        position += count
    }

    fun reset(to: Int) {
        position = to
    }

    fun fail(message: String): Nothing = fail(code = DiagnosticCode.MessageSyntax, offset = position, text = message)

    fun fail(code: DiagnosticCode, offset: Int, text: String): Nothing {
        problem = MessageProblem(code = code, offset = offset, text = text)
        throw MessageException(text)
    }

    fun accept(token: String): Boolean {
        val isThere = startsWith(token)
        if (isThere) advance(token.length)
        return isThere
    }

    fun expect(token: String) {
        if (!accept(token)) fail("Expected $token")
    }

    fun skipOptional(): Boolean {
        val start = position
        while (Characters.isWhitespace(current) || Characters.isBidi(current)) advance()
        val skipped = text.substring(startIndex = start, endIndex = position)
        return skipped.any(Characters::isWhitespace)
    }

    fun skipRequired() {
        if (!skipOptional()) fail("Expected a space")
    }

    fun name(): String {
        if (Characters.isBidi(current)) advance()
        val start = position
        if (isAtEnd || !Characters.isNameStart(text.codePointAt(position))) fail("Expected a name")
        val name = nameCharacters(start)
        if (Characters.isBidi(current)) advance()
        return name
    }

    fun nameCharacters(start: Int = position): String {
        while (!isAtEnd && Characters.isNamePart(text.codePointAt(position))) {
            advance(Character.charCount(text.codePointAt(position)))
        }
        return Normalizer.normalize(text.substring(startIndex = start, endIndex = position), Normalizer.Form.NFC)
    }

    companion object {
        const val ESCAPES: String = """Expected \\, \{, \| or \}"""
    }
}
