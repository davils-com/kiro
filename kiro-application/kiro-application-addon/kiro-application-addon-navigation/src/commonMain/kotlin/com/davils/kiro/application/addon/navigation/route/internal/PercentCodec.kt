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

@file:OptIn(DavilsExperimental::class)

package com.davils.kiro.application.addon.navigation.route.internal

import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kore.core.annotation.DavilsExperimental
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.flatMap
import com.davils.kore.core.outcome.mapFailure
import com.davils.kore.core.text.encoding.DecodedText
import com.davils.kore.core.text.encoding.TextEncoding
import com.davils.kore.core.text.encoding.decodeText

private const val HEX_DIGITS: String = "0123456789ABCDEF"
private const val HEX_RADIX: Int = 16
private const val ESCAPE: Char = '%'
private const val ESCAPE_LENGTH: Int = 3
private const val PAIR_LENGTH: Int = 2
private const val NIBBLE_BITS: Int = 4
private const val NIBBLE_MASK: Int = 0x0F
private const val BYTE_MASK: Int = 0xFF
private const val UNRESERVED_MARKS: String = "-._~"
private const val SUB_DELIMITERS: String = "!$&'()*+,;=:@"
private const val QUERY_DELIMITERS: String = "&=+"
private const val LAST_CONTROL: Char = '\u001F'
private const val DELETE: Char = '\u007F'
private val C1_CONTROLS: CharRange = '\u0080'..'\u009F'

internal object PercentCodec {
    fun encode(text: String): String? = encodedWellFormed(text).takeIf { isWellFormed(text) }

    fun encodedWellFormed(text: String): String {
        val bytes = text.encodeToByteArray()
        val encoded = StringBuilder(bytes.size)
        bytes.forEach { byte -> appendEncoded(encoded, byte.toInt() and BYTE_MASK) }
        return encoded.toString()
    }

    fun decode(text: String, isQuery: Boolean): Outcome<String, LinkRefusal> {
        val isInvalid = text.any { character -> character != ESCAPE && !isAllowed(character, isQuery) }
        if (isInvalid) return Outcome.Failure(LinkRefusal.InvalidCharacter)
        return when (ESCAPE in text) {
            true -> decodedEscapes(text)
            false -> checked(text)
        }
    }

    fun isUnreserved(character: Char): Boolean = isAsciiLetterOrDigit(character) || character in UNRESERVED_MARKS

    fun isControl(character: Char): Boolean =
        character <= LAST_CONTROL || character == DELETE || character in C1_CONTROLS

    private fun decodedEscapes(text: String): Outcome<String, LinkRefusal> {
        val bytes = bytesOf(text) ?: return Outcome.Failure(LinkRefusal.InvalidEscape)
        val decoded = decodeText(bytes, TextEncoding.Utf8).mapFailure { _ -> LinkRefusal.InvalidEncoding }
        return decoded.flatMap(::unmarked)
    }

    private fun unmarked(text: DecodedText): Outcome<String, LinkRefusal> =
        refused(LinkRefusal.InvalidEncoding.takeIf { text.hasByteOrderMark }) ?: checked(text.text)

    private fun checked(text: String): Outcome<String, LinkRefusal> =
        refused(LinkRefusal.ControlCharacter.takeIf { text.any(::isControl) }) ?: Outcome.Success(text)

    private fun bytesOf(text: String): ByteArray? {
        val bytes = ByteArray(text.length)
        var size = 0
        var index = 0
        var isValid = true
        while (isValid && index < text.length) {
            val character = text[index]
            val byte = byteAt(text, index)
            isValid = byte != null
            bytes[size] = (byte ?: 0).toByte()
            size += 1
            index += ESCAPE_LENGTH.takeIf { character == ESCAPE } ?: 1
        }
        return bytes.copyOf(size).takeIf { isValid }
    }

    private fun byteAt(text: String, index: Int): Int? {
        val character = text[index]
        if (character != ESCAPE) return character.code
        val digits = listOfNotNull(digitAt(text, index + 1), digitAt(text, index + 2))
        return digits.takeIf { digits.size == PAIR_LENGTH }?.let { [high, low] -> high shl NIBBLE_BITS or low }
    }

    private fun digitAt(text: String, index: Int): Int? {
        val character = text.getOrNull(index)
        return character?.digitToIntOrNull(radix = HEX_RADIX)
    }

    private fun appendEncoded(target: StringBuilder, byte: Int) {
        val character = byte.toChar()
        if (isUnreserved(character)) {
            target.append(character)
            return
        }
        target.append(ESCAPE)
        target.append(HEX_DIGITS[byte shr NIBBLE_BITS])
        target.append(HEX_DIGITS[byte and NIBBLE_MASK])
    }

    private fun isAllowed(character: Char, isQuery: Boolean): Boolean {
        val isDelimiter = character in SUB_DELIMITERS && !(isQuery && character in QUERY_DELIMITERS)
        return isUnreserved(character) || isDelimiter
    }

    private fun isAsciiLetterOrDigit(character: Char): Boolean =
        character in 'a'..'z' || character in 'A'..'Z' || character in '0'..'9'

    private fun isWellFormed(text: String): Boolean {
        var index = 0
        var isValid = true
        while (isValid && index < text.length) {
            val character = text[index]
            val next = text.getOrNull(index + 1)
            val isPair = character.isHighSurrogate() && next != null && next.isLowSurrogate()
            isValid = isPair || !character.isSurrogate()
            index += PAIR_LENGTH.takeIf { isPair } ?: 1
        }
        return isValid
    }
}
