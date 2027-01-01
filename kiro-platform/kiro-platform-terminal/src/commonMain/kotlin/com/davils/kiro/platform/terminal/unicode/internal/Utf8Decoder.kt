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

package com.davils.kiro.platform.terminal.unicode.internal

private const val CONTINUATION_BITS: Int = 6

private const val CONTINUATION_MASK: Int = 0x3F

private const val CONTINUATION_START: Int = 0x80

private const val CONTINUATION_END: Int = 0xBF

private const val TWO: Int = 0xC2

private const val THREE: Int = 0xE0

private const val FOUR: Int = 0xF0

private const val LAST_LEAD: Int = 0xF4

private const val TWO_MASK: Int = 0x1F

private const val THREE_MASK: Int = 0x0F

private const val FOUR_MASK: Int = 0x07

private const val OVERLONG_THREE: Int = 0xA0

private const val SURROGATE_LEAD: Int = 0xED

private const val SURROGATE_END: Int = 0x9F

private const val OVERLONG_FOUR: Int = 0x90

private const val TOO_LARGE_END: Int = 0x8F

internal class Utf8Decoder {
    private var missing: Int = 0
    private var value: Int = 0
    private var low: Int = CONTINUATION_START
    private var high: Int = CONTINUATION_END

    val isOpen: Boolean get() = missing > 0

    fun isContinuing(byte: Int): Boolean = missing > 0 && byte in low..high

    fun reset() {
        missing = 0
        low = CONTINUATION_START
        high = CONTINUATION_END
    }

    fun lead(byte: Int): Boolean {
        reset()
        if (byte !in TWO..LAST_LEAD) return false
        when {
            byte < THREE -> open(count = 1, bits = byte and TWO_MASK)
            byte < FOUR -> open(count = 2, bits = byte and THREE_MASK)
            byte <= LAST_LEAD -> open(count = 3, bits = byte and FOUR_MASK)
        }
        when (byte) {
            THREE -> low = OVERLONG_THREE
            SURROGATE_LEAD -> high = SURROGATE_END
            FOUR -> low = OVERLONG_FOUR
            LAST_LEAD -> high = TOO_LARGE_END
        }
        return true
    }

    fun next(byte: Int): Int {
        value = value shl CONTINUATION_BITS or (byte and CONTINUATION_MASK)
        missing -= 1
        low = CONTINUATION_START
        high = CONTINUATION_END
        return value.takeIf { missing == 0 } ?: PENDING
    }

    private fun open(count: Int, bits: Int) {
        missing = count
        value = bits
    }

    companion object {
        const val PENDING: Int = -1
        const val REPLACEMENT: Int = 0xFFFD
    }
}
