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

package com.davils.kiro.ui.motion.typewriter

import com.davils.kiro.ui.motion.glyphLength

internal class TypedText private constructor(
    private val before: TypedText?,
    private val part: String,
    private val glyph: String,
    val length: Int,
) {
    val isEmpty: Boolean get() = length == 0

    fun plus(part: String): TypedText {
        val whole = glyph + part
        val isJoined = glyph.isNotEmpty() && glyphLength(text = whole, index = 0) > glyph.length
        val last = whole.takeIf { isJoined } ?: part
        return TypedText(before = this, part = part, glyph = last, length = length + part.length)
    }

    fun withoutLast(): TypedText {
        val end = length - glyph.length
        var text = this
        while (text.length > end) text = text.before ?: Empty
        return text
    }

    override fun toString(): String {
        val parts = generateSequence(this) { text -> text.before }.map { text -> text.part }
        val inOrder = parts.toList().asReversed()
        return inOrder.joinToString(separator = "")
    }

    companion object {
        val Empty: TypedText = TypedText(before = null, part = "", glyph = "", length = 0)
    }
}
