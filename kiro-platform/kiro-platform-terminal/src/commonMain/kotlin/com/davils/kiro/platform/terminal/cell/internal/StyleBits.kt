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

package com.davils.kiro.platform.terminal.cell.internal

internal object StyleBits {
    const val BOLD: Int = 1
    const val FAINT: Int = 2
    const val ITALIC: Int = 4
    const val BLINK: Int = 8
    const val INVERSE: Int = 16
    const val HIDDEN: Int = 32
    const val STRUCK: Int = 64
    const val OVERLINED: Int = 128
    const val PROTECTED: Int = 1 shl 11
    const val WIDE: Int = 1 shl 12
    const val SECOND_HALF: Int = 1 shl 13
    const val FILLER: Int = 1 shl 14
    const val SCALED: Int = 1 shl 15
    const val UNDERLINE: Int = 7 shl 8
    const val PLACE: Int = WIDE or SECOND_HALF or FILLER

    private const val UNDERLINE_SHIFT: Int = 8

    fun underlineOf(bits: Int): Int = bits and UNDERLINE shr UNDERLINE_SHIFT

    fun withUnderline(bits: Int, kind: Int): Int = bits and UNDERLINE.inv() or (kind shl UNDERLINE_SHIFT)
}
