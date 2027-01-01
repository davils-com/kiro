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

package com.davils.kiro.platform.terminal.picture.internal

import com.davils.kiro.platform.terminal.fixture.png
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val LENGTH: Int = 64

private const val SHORT: Int = 20

private const val HEX: Int = 16

private val SIZE: Pair<Int, Int> = 300 to 200

private const val RIFF: String = "52 49 46 46 0 0 0 0 57 45 42 50 56 50 38"

private fun bytesOf(text: String): ByteArray {
    val bytes = text.split(' ').map { part -> part.toInt(HEX).toByte() }
    return bytes.toByteArray().copyOf(LENGTH)
}

class PictureHeadersTest : FunSpec({
    test("the size of every known kind of file is read") {
        val files = listOf(
            "47 49 46 38 39 61 2C 01 C8 00",
            "42 4D 0 0 0 0 0 0 0 0 0 0 0 0 28 0 0 0 2C 01 0 0 C8 0 0 0",
            "42 4D 0 0 0 0 0 0 0 0 0 0 0 0 28 0 0 0 2C 01 0 0 38 FF FF FF",
            "FF D8 FF E0 00 04 01 02 FF C0 00 11 08 00 C8 01 2C 03",
            "$RIFF 58 A 0 0 0 0 0 0 0 2B 01 0 C7 0 0",
            "$RIFF 4C 0 0 0 0 2F 2B C1 31 0",
            "$RIFF 20 0 0 0 0 0 0 0 9D 01 2A 2C 01 C8 0",
        )
        files.forEach { text -> PictureHeaders.sizeOf(bytesOf(text)) shouldBe SIZE }
        PictureHeaders.sizeOf(png("300x200")) shouldBe SIZE
    }

    test("what is cut off or no picture has no size") {
        val files = listOf("FF D8 FF E0 00 04", "FF D8 FF E0 FF FF", "01 02", "52 49 46 46 0 0 0 0 57 41 56 45")
        files.forEach { text -> PictureHeaders.sizeOf(bytesOf(text)).shouldBeNull() }
        PictureHeaders.sizeOf(png("300x200").copyOf(SHORT)).shouldBeNull()
    }
})
