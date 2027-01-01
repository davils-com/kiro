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

private const val SUPPLEMENT: Int = 0x1_0000

private const val HALF_BITS: Int = 10

private const val HALF_MASK: Int = 0x3FF

private const val HIGH: Int = 0xD800

private const val LOW: Int = 0xDC00

internal fun StringBuilder.appendCode(codePoint: Int): StringBuilder {
    if (codePoint < SUPPLEMENT) return append(codePoint.toChar())
    val rest = codePoint - SUPPLEMENT
    append((HIGH + (rest shr HALF_BITS)).toChar())
    return append((LOW + (rest and HALF_MASK)).toChar())
}

internal fun codeText(codePoint: Int): String = buildString(2) { appendCode(codePoint) }

internal inline fun CharSequence.forEachCode(action: (index: Int, codePoint: Int) -> Unit) {
    var index = 0
    while (index < length) {
        val code = codeAt(index)
        action(index, code)
        index += codeSize(code)
    }
}

internal fun codeSize(codePoint: Int): Int = 2.takeIf { codePoint >= SUPPLEMENT } ?: 1

internal fun CharSequence.codeAt(index: Int): Int {
    val high = this[index]
    val low = getOrNull(index + 1)
    if (!high.isHighSurrogate() || low?.isLowSurrogate() != true) return high.code
    return SUPPLEMENT + (high.code - HIGH shl HALF_BITS) + (low.code - LOW)
}
