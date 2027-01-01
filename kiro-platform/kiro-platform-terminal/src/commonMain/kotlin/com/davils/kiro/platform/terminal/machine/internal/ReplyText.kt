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

package com.davils.kiro.platform.terminal.machine.internal

import com.davils.kiro.platform.terminal.cursor.CursorPaint

private const val CHANNEL: Int = 0x101

private const val BYTE: Int = 0xFF

private const val RED_SHIFT: Int = 16

private const val GREEN_SHIFT: Int = 8

private const val RADIX: Int = 16

private const val DIGITS: Int = 4

internal class ReplyText private constructor(val text: String) {
    companion object {
        fun color(number: Int, index: Int?, rgb: Int): ReplyText {
            val place = index?.let { ";$it" }.orEmpty()
            val channels = listOf(rgb shr RED_SHIFT, rgb shr GREEN_SHIFT, rgb).map { value -> wide(value and BYTE) }
            return ReplyText("]$number$place;rgb:${channels.joinToString("/")}\u001B\\")
        }

        fun style(numbers: List<String>): ReplyText {
            require(numbers.all { part -> part.all { char -> char.isDigit() || char == ':' } }) { "Numbers only" }
            return ReplyText("P1\$r${numbers.joinToString(";")}m\u001B\\")
        }

        fun capability(known: KnownCapability): ReplyText =
            ReplyText("P1+r${hex(known.key)}${known.value?.let { value -> "=${hex(value)}" }.orEmpty()}\u001B\\")

        fun picture(id: Long, number: Long, place: Long, answer: PictureAnswer): ReplyText {
            val keys = listOf("i" to id, "I" to number, "p" to place).filter { [_, value] -> value > 0 }
            val text = keys.joinToString(",") { [key, value] -> "$key=$value" }
            return ReplyText("_G$text;${answer.text}\u001B\\")
        }

        fun cursors(places: List<Triple<Int, Int, Int>>): ReplyText {
            val parts = places.map { [y, x, shape] -> ";$shape:2:${y + 1}:${x + 1}" }
            return ReplyText("[>100${parts.joinToString(separator = "")} q")
        }

        fun cursorPaints(text: CursorPaint, cursor: CursorPaint): ReplyText =
            ReplyText("[>101;30:${paint(text)};40:${paint(cursor)} q")

        private fun paint(paint: CursorPaint): String {
            val rgb = paint.color?.rgb
            val exact = rgb?.let { "2:${it shr RED_SHIFT}:${it shr GREEN_SHIFT and BYTE}:${it and BYTE}" }
            val known = exact ?: paint.color?.index?.let { "5:$it" }
            return known ?: "1".takeIf { paint.isSwapped } ?: "0"
        }

        private fun wide(value: Int): String =
            (value * CHANNEL).toString(RADIX).padStart(length = DIGITS, padChar = '0')

        private fun hex(text: String): String = text.encodeToByteArray().joinToString(separator = "") { byte ->
            val digits = (byte.toInt() and BYTE).toString(RADIX)
            digits.uppercase().padStart(length = 2, padChar = '0')
        }
    }
}
