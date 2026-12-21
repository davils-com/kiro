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

private const val LOW_ECC: String =
    "7 10 15 20 26 18 20 24 30 18 20 24 26 30 22 24 28 30 28 28 28 28 30 30 26 28 30 30 30 30 30 30 30 30 30 30 " +
        "30 30 30 30"
private const val MEDIUM_ECC: String =
    "10 16 26 18 24 16 18 22 22 26 30 22 22 24 24 28 28 26 26 26 26 28 28 28 28 28 28 28 28 28 28 28 28 28 28 " +
        "28 28 28 28 28"
private const val QUARTILE_ECC: String =
    "13 22 18 26 18 24 18 22 20 24 28 26 24 20 30 24 28 28 26 30 28 30 30 30 30 28 30 30 30 30 30 30 30 " +
        "30 30 30 30 30 30 30"
private const val HIGH_ECC: String =
    "17 28 22 16 22 28 26 26 24 28 24 28 22 24 24 30 28 28 26 28 30 24 30 30 30 30 30 30 30 30 30 30 " +
        "30 30 30 30 30 30 30 30"
private const val LOW_BLOCKS: String =
    "1 1 1 1 1 2 2 2 2 4 4 4 4 4 6 6 6 6 7 8 8 9 9 10 12 12 12 13 14 15 16 17 18 19 19 20 21 22 " +
        "24 25"
private const val MEDIUM_BLOCKS: String =
    "1 1 1 2 2 4 4 4 5 5 5 8 9 9 10 10 11 13 14 16 17 17 18 20 21 23 25 26 28 29 31 33 35 37 " +
        "38 40 43 45 47 49"
private const val QUARTILE_BLOCKS: String =
    "1 1 2 2 4 4 6 6 8 8 8 10 12 16 12 17 16 18 21 20 23 23 25 27 29 34 34 35 38 40 43 45 " +
        "48 51 53 56 59 62 65 68"
private const val HIGH_BLOCKS: String =
    "1 1 2 4 4 4 5 6 8 8 11 11 16 16 18 16 19 21 25 25 25 34 30 32 35 37 40 42 45 48 " +
        "51 54 57 60 63 66 70 74 77 81"
private const val FORMAT_LOW: Int = 1
private const val FORMAT_MEDIUM: Int = 0
private const val FORMAT_QUARTILE: Int = 3
private const val FORMAT_HIGH: Int = 2

private fun numbersOf(text: String): List<Int> = text.split(' ').map(String::toInt)

internal object QrTables {
    const val MIN_VERSION: Int = 1
    const val MAX_VERSION: Int = 40

    private val eccPerBlock: Map<QrErrorCorrection, List<Int>> = mapOf(
        QrErrorCorrection.Low to numbersOf(LOW_ECC),
        QrErrorCorrection.Medium to numbersOf(MEDIUM_ECC),
        QrErrorCorrection.Quartile to numbersOf(QUARTILE_ECC),
        QrErrorCorrection.High to numbersOf(HIGH_ECC),
    )
    private val blocks: Map<QrErrorCorrection, List<Int>> = mapOf(
        QrErrorCorrection.Low to numbersOf(LOW_BLOCKS),
        QrErrorCorrection.Medium to numbersOf(MEDIUM_BLOCKS),
        QrErrorCorrection.Quartile to numbersOf(QUARTILE_BLOCKS),
        QrErrorCorrection.High to numbersOf(HIGH_BLOCKS),
    )
    private val formats: Map<QrErrorCorrection, Int> = mapOf(
        QrErrorCorrection.Low to FORMAT_LOW,
        QrErrorCorrection.Medium to FORMAT_MEDIUM,
        QrErrorCorrection.Quartile to FORMAT_QUARTILE,
        QrErrorCorrection.High to FORMAT_HIGH,
    )

    fun eccPerBlock(version: Int, level: QrErrorCorrection): Int = eccPerBlock.getValue(level)[version - 1]

    fun blocks(version: Int, level: QrErrorCorrection): Int = blocks.getValue(level)[version - 1]

    fun formatBits(level: QrErrorCorrection): Int = formats.getValue(level)
}
