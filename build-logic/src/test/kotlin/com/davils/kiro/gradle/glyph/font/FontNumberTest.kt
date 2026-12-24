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

package com.davils.kiro.gradle.glyph.font

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.nio.ByteBuffer

private fun numberOf(vararg bytes: Int): Pair<Int, Int> {
    val buffer = ByteBuffer.wrap(ByteArray(bytes.size) { index -> bytes[index].toByte() })
    val number = FontNumber.read(bytes = FontBytes(buffer), offset = 0)
    return number.value to number.size
}

class FontNumberTest : FunSpec({
    test("reads the five ways a number is written") {
        numberOf(139) shouldBe (0 to 1)
        numberOf(247, 0) shouldBe (108 to 2)
        numberOf(254, 255) shouldBe (-1131 to 2)
        numberOf(28, 0xFF, 0xFE) shouldBe (-2 to 3)
        numberOf(29, 0, 1, 0, 0) shouldBe (65_536 to 5)
    }
})
