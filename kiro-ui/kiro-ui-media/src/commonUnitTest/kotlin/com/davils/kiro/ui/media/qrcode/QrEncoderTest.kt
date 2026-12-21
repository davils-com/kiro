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

package com.davils.kiro.ui.media.qrcode

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HELLO_DATA: String = "32 91 11 120 209 114 220 77 67 64 236 17 236 17 236 17"
private const val HELLO_ECC: String = "196 35 39 119 235 215 231 226 93 23"
private const val ECC_LENGTH: Int = 10
private const val LOW_MASK_ZERO: Int = 0x77C4
private const val MEDIUM_MASK_ZERO: Int = 0x5412
private const val QUARTILE_MASK_ZERO: Int = 0x355F
private const val HIGH_MASK_ZERO: Int = 0x1689
private const val VERSION_SEVEN: Int = 7
private const val VERSION_SEVEN_INFO: Int = 0x07C94
private const val VERSION_BITS: Int = 18
private const val VERSION_EDGE: Int = 11
private const val VERSION_ROW: Int = 3
private const val ADDRESS: String = "https://davils.com/kiro"
private const val UNICODE: String = "Grüße aus Köln, 東京 und مرحبا"
private const val LONG_LENGTH: Int = 2953
private const val LARGEST: Int = 40
private const val FIRST_SIZE: Int = 21
private const val FINDER_INNER: Int = 3
private const val HIGHEST_BIT: Int = 0x80
private const val REDUCED: Int = 0x1D
private const val VERSIONS: String = "1 2 7 40"
private const val FIRST_MEDIUM_CODEWORDS: Int = 16
private const val TIMING_FROM: Int = 8
private const val TIMING_TO: Int = 12
private const val TIMING_ROW: Int = 6
private const val FORMAT_LINE: Int = 8

private fun positionsOf(version: Int): String = QrMatrix.alignmentPositions(version).joinToString(separator = " ")

private fun numbers(text: String): List<Int> = text.split(' ').map(String::toInt)

private fun capacities(version: Int): String =
    QrErrorCorrection.entries.joinToString(separator = " ") { level -> "${QrEncoder.capacity(version, level)}" }

private fun formatOf(level: QrErrorCorrection): Int {
    val matrix = QrMatrix(version = 1)
    matrix.drawFormat(level = level, mask = 0)
    return QrReader(matrix = matrix, level = level).format()
}

class QrEncoderTest : FunSpec({
    context("error correction") {
        test("computes the error correction codewords of the example of the standard") {
            ReedSolomon(ECC_LENGTH).remainder(numbers(HELLO_DATA)) shouldBe numbers(HELLO_ECC)
        }

        test("multiplies in the field of the code") {
            ReedSolomon.multiply(x = 2, y = HIGHEST_BIT) shouldBe REDUCED
            ReedSolomon.multiply(x = REDUCED, y = 1) shouldBe REDUCED
            ReedSolomon.multiply(x = 0, y = REDUCED) shouldBe 0
        }
    }

    context("versions") {
        test("hold as many bytes as the table of the standard says") {
            capacities(version = 1) shouldBe "17 14 11 7"
            capacities(version = 10) shouldBe "271 213 151 119"
            capacities(version = LARGEST) shouldBe "2953 2331 1663 1273"
        }

        test("count their modules and codewords") {
            val modules = numbers(VERSIONS).map { version -> QrEncoder.rawModules(version) }

            modules.joinToString(separator = " ") shouldBe "208 359 1568 29648"
            QrEncoder.dataCodewords(version = 1, level = QrErrorCorrection.Medium) shouldBe FIRST_MEDIUM_CODEWORDS
        }

        test("place their alignment patterns") {
            QrMatrix.alignmentPositions(version = 1) shouldBe emptyList()
            positionsOf(version = 2) shouldBe "6 18"
            positionsOf(version = VERSION_SEVEN) shouldBe "6 22 38"
            positionsOf(version = 32) shouldBe "6 34 60 86 112 138"
            positionsOf(version = 36) shouldBe "6 24 50 76 102 128 154"
            positionsOf(version = LARGEST) shouldBe "6 30 58 86 114 142 170"
        }

        test("write the format of every level as the standard lists it") {
            formatOf(QrErrorCorrection.Low) shouldBe LOW_MASK_ZERO
            formatOf(QrErrorCorrection.Medium) shouldBe MEDIUM_MASK_ZERO
            formatOf(QrErrorCorrection.Quartile) shouldBe QUARTILE_MASK_ZERO
            formatOf(QrErrorCorrection.High) shouldBe HIGH_MASK_ZERO
        }

        test("write the version from version 7 on") {
            val matrix = QrMatrix(version = VERSION_SEVEN)
            matrix.drawFunctionPatterns(QrErrorCorrection.Low)
            val bits = (0 until VERSION_BITS).sumOf { index ->
                val x = matrix.size - VERSION_EDGE + index % VERSION_ROW
                val y = index / VERSION_ROW
                matrix[x, y] shouldBe matrix[y, x]
                (1 shl index).takeIf { matrix[x, y] } ?: 0
            }
            bits shouldBe VERSION_SEVEN_INFO
        }
    }

    context("codes") {
        test("take the smallest version that holds the text and draw the patterns of the standard") {
            val matrix = QrEncoder.encode(text = "HELLO", level = QrErrorCorrection.Medium)

            matrix.size shouldBe FIRST_SIZE
            matrix[0, 0] shouldBe true
            matrix[1, 1] shouldBe false
            matrix[FINDER_INNER, FINDER_INNER] shouldBe true
            matrix[matrix.size - 1, 0] shouldBe true
            matrix[0, matrix.size - 1] shouldBe true
            val timing = (TIMING_FROM..TIMING_TO).map { x -> matrix[x, TIMING_ROW] }
            timing.joinToString(separator = " ") shouldBe "true false true false true"
            matrix[FORMAT_LINE, matrix.size - FORMAT_LINE] shouldBe true
        }

        test("read back as the text they hold at every level") {
            QrErrorCorrection.entries.forEach { level ->
                listOf("HELLO", ADDRESS, UNICODE, "").forEach { text ->
                    val matrix = QrEncoder.encode(text = text, level = level)
                    QrReader(matrix = matrix, level = level).read() shouldBe text
                }
            }
        }

        test("read back from large versions with many blocks") {
            val text = "Kiro ".repeat(n = 200)
            val matrix = QrEncoder.encode(text = text, level = QrErrorCorrection.High)
            val longest = "x".repeat(n = LONG_LENGTH)
            val largest = QrEncoder.encode(text = longest, level = QrErrorCorrection.Low)

            QrReader(matrix = matrix, level = QrErrorCorrection.High).read() shouldBe text
            largest.version shouldBe LARGEST
            QrReader(matrix = largest, level = QrErrorCorrection.Low).read() shouldBe longest
        }

        test("refuse a text that no version holds") {
            shouldThrow<IllegalArgumentException> {
                QrEncoder.encode(text = "x".repeat(n = LONG_LENGTH + 1), level = QrErrorCorrection.Low)
            }
        }
    }
})
