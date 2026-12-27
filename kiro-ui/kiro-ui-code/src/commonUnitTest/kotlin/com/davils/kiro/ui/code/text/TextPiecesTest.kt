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

package com.davils.kiro.ui.code.text

import androidx.compose.ui.text.TextRange
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.shouldBe

private const val ROOM: Int = 5_000
private const val SHORT: Int = 100
private const val MANY: Int = 40
private const val WORD: String = "word "
private const val FACE: String = "\uD83D\uDE00"
private const val JOINED: String = "\uD83D\uDC68\u200D\uD83D\uDC67"

private fun piecesOf(text: String): List<String> =
    textPiecesOf(text).map { piece -> text.substring(startIndex = piece.start, endIndex = piece.end) }

class TextPiecesTest : FunSpec({
    test("a text that fits is one piece") {
        textPiecesOf("") shouldContainExactly listOf(TextRange.Zero)
        textPiecesOf("a".repeat(ROOM)) shouldContainExactly listOf(TextRange(start = 0, end = ROOM))
    }

    test("a longer text ends a piece at the last line break, which belongs to none") {
        val line = "a".repeat(ROOM)
        val short = "b".repeat(SHORT)
        val end = "$short\n$short"

        piecesOf(listOf(short, line, end).joinToString("\n")) shouldContainExactly listOf(short, line, end)
        piecesOf("\n$line$line") shouldContainExactly listOf("", line, line)
    }

    test("a longer line ends a piece after a space and loses nothing") {
        val text = WORD.repeat(ROOM)
        val pieces = piecesOf(text)

        pieces.joinToString("") shouldBe text
        pieces.forEach { piece ->
            piece.length shouldBeLessThanOrEqualTo ROOM
            piece.endsWith(WORD) shouldBe true
        }
    }

    test("a longer word ends a piece between two letters") {
        listOf(FACE, JOINED, "e\u0301").forEach { letter ->
            val text = "a" + letter.repeat(ROOM)
            val pieces = piecesOf(text)

            pieces.joinToString("") shouldBe text
            pieces.drop(1).forEach { piece -> piece.startsWith(letter) shouldBe true }
        }
    }

    test("a letter that is longer than a piece is divided, and no character with it") {
        listOf("\u0301", "\u200D", "$FACE\u200D").forEach { part ->
            val text = "a" + part.repeat(ROOM)
            val pieces = piecesOf(text)

            pieces.joinToString("") shouldBe text
            pieces.forEach { piece ->
                piece.length shouldBeLessThanOrEqualTo ROOM
                piece.first().isLowSurrogate() shouldBe false
            }
        }
    }

    test("a range that belongs together stays in one piece") {
        val text = WORD.repeat(ROOM)
        val across = TextRange(start = ROOM - 1, end = ROOM + 1)
        val long = TextRange(start = ROOM + 2, end = ROOM * 3 + 1)
        val pieces = textPiecesOf(text = text, whole = listOf(TextRange(start = 0, end = 1), across, long))

        listOf(across, long).forEach { range ->
            pieces.filter { piece -> piece.contains(range) } shouldHaveSize 1
        }
        val shown = pieces.map { piece -> text.substring(startIndex = piece.start, endIndex = piece.end) }
        shown.joinToString("") shouldBe text
    }

    test("the pieces are as many as the text is long") {
        listOf("a", "a\n", "a ", "\n").forEach { part ->
            textPiecesOf(part.repeat(ROOM * MANY)).size shouldBeLessThanOrEqualTo part.length * MANY + 1
        }
    }
})
