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

package com.davils.kiro.platform.web.resource.internal

internal object ResourcePath {
    private const val LONGEST: Int = 2_048
    private const val RADIX: Int = 16
    private const val DIGITS: Int = 2
    private const val BYTE: Int = 0xFF
    private const val PLAIN: String = "-_.~/"

    fun of(path: String): String? {
        val end = path.indexOfAny(charArrayOf('?', '#')).takeIf { index -> index >= 0 } ?: path.length
        val written = path.take(end).removePrefix("/")
        val name = written.takeIf { text -> text.length <= LONGEST }?.let(::decoded)
        return name?.takeIf(::isInside)
    }

    fun written(path: String): String {
        val bytes = path.removePrefix("/").encodeToByteArray()
        return bytes.joinToString(separator = "", transform = ::written)
    }

    private fun written(byte: Byte): String {
        val code = byte.toInt() and BYTE
        val character = code.toChar()
        val digits = code.toString(RADIX).padStart(length = DIGITS, padChar = '0')
        return character.toString().takeIf { isPlain(character) } ?: "%$digits"
    }

    private fun isPlain(character: Char): Boolean =
        character in 'a'..'z' || character in 'A'..'Z' || character in '0'..'9' || character in PLAIN

    private fun isInside(path: String): Boolean {
        val isPlain = path.none { character -> character.isISOControl() || character == '\\' || character == ':' }
        return isPlain && path.split('/').none { step -> step.isEmpty() || step == "." || step == ".." }
    }

    private fun decoded(text: String): String? {
        val bytes = mutableListOf<Byte>()
        var index = 0
        while (index < text.length) {
            val [code, length] = codeAt(text = text, index = index) ?: return null
            bytes += code.toByte()
            index += length
        }
        val name = runCatching { bytes.toByteArray().decodeToString(throwOnInvalidSequence = true) }
        return name.getOrNull()
    }

    private fun codeAt(text: String, index: Int): Pair<Int, Int>? {
        val character = text[index]
        if (character != '%') return (character.code to 1).takeIf { character in '!'..'~' }
        val digits = text.drop(index + 1).take(DIGITS)
        val isNumber = digits.length == DIGITS && digits.none { digit -> digit in "+-" }
        val code = digits.takeIf { isNumber }?.toIntOrNull(RADIX)
        return code?.let { found -> found to 1 + DIGITS }
    }
}
