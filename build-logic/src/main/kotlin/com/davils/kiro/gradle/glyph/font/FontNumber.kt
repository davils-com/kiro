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

private const val SHORT_NUMBER: Int = 28
private const val LONG_NUMBER: Int = 29
private const val SMALL: Int = 139
private const val MIDDLE: Int = 247
private const val NEGATIVE: Int = 251
private const val GAP: Int = 108
private const val PAGE: Int = 256
private const val SHORT_SIZE: Int = 3
private const val LONG_SIZE: Int = 5

internal class FontNumber(val value: Int, val size: Int) {
    companion object {
        fun read(bytes: FontBytes, offset: Int): FontNumber {
            val first = bytes.byte(offset)
            if (first == SHORT_NUMBER) return FontNumber(value = bytes.short(offset + 1), size = SHORT_SIZE)
            if (first == LONG_NUMBER) return FontNumber(value = bytes.int(offset + 1), size = LONG_SIZE)
            if (first < MIDDLE) return FontNumber(value = first - SMALL, size = 1)
            val next = bytes.byte(offset + 1)
            if (first < NEGATIVE) return FontNumber(value = (first - MIDDLE) * PAGE + next + GAP, size = 2)
            return FontNumber(value = -(first - NEGATIVE) * PAGE - next - GAP, size = 2)
        }
    }
}
