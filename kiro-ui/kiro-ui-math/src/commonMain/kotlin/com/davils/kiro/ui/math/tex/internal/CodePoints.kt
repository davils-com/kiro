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

package com.davils.kiro.ui.math.tex.internal

private const val FIRST_PAIR: Int = 0x10000
private const val HIGH: Int = 0xD800
private const val LOW: Int = 0xDC00
private const val SHIFT: Int = 10

internal fun codeOf(text: String): Int {
    val [first, second] = text.first() to text.getOrNull(1)
    if (second == null) return first.code
    val page = first.code - HIGH
    val high = page shl SHIFT
    return FIRST_PAIR + high + second.code - LOW
}

internal fun textOf(code: Int): String {
    if (code < FIRST_PAIR) return Char(code).toString()
    val rest = code - FIRST_PAIR
    val pair = charArrayOf(Char(HIGH + (rest shr SHIFT)), Char(LOW + rest % (1 shl SHIFT)))
    return pair.concatToString()
}
