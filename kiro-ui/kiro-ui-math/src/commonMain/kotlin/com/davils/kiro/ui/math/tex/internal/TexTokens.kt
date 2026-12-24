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

package com.davils.kiro.ui.math.tex.internal

import com.davils.kiro.ui.math.Limits
import com.davils.kiro.ui.math.formula.FormulaFailure
import com.davils.kiro.ui.math.formula.FormulaFailureReason

internal class TexTokens(private val source: String) {
    private val tokens = TexScanner(source).tokens()
    private var index: Int = 0
    private var depth: Int = 0

    var failure: FormulaFailure? = null
        private set

    val next: TexToken get() = tokens[index]

    val isAtEnd: Boolean get() = next.kind == TexTokenKind.End

    fun take(): TexToken {
        val token = next
        if (!isAtEnd) index += 1
        return token
    }

    fun takeIf(kind: TexTokenKind): Boolean {
        val isFound = next.kind == kind
        if (isFound) index += 1
        return isFound
    }

    fun takeIf(sign: String): Boolean {
        val isFound = next.kind == TexTokenKind.Character && next.text == sign
        if (isFound) index += 1
        return isFound
    }

    fun fail(reason: FormulaFailureReason, position: Int = next.start) {
        if (failure == null) failure = FormulaFailure(reason = reason, position = position)
        index = tokens.lastIndex
    }

    fun expect(kind: TexTokenKind) {
        if (!takeIf(kind)) fail(FormulaFailureReason.Incomplete)
    }

    fun nested(read: () -> MathNode): MathNode {
        if (depth >= Limits.DEPTH) {
            fail(FormulaFailureReason.TooComplex)
            return Nothing
        }
        depth += 1
        val node = read()
        depth -= 1
        return node
    }

    fun rawGroup(): String {
        val open = next
        expect(TexTokenKind.GroupStart)
        var level = 1
        while (level > 0 && !isAtEnd) {
            val token = take()
            if (token.kind == TexTokenKind.GroupStart) level += 1
            if (token.kind == TexTokenKind.GroupEnd) level -= 1
        }
        if (level > 0) fail(FormulaFailureReason.Incomplete)
        if (failure != null) return ""
        return source.substring(startIndex = open.end, endIndex = tokens[index - 1].start)
    }

    companion object {
        val Nothing: MathNode = MathNode.Row(emptyList())
    }
}
