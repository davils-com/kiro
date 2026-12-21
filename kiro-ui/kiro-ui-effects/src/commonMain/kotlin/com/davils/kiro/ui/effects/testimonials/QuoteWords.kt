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

package com.davils.kiro.ui.effects.testimonials

private const val TURNS: Int = 5

internal fun wordEndsOf(text: String): IntArray {
    val ends = mutableListOf<Int>()
    text.forEachIndexed { index, character ->
        val isLast = index == text.lastIndex || text[index + 1].isWhitespace()
        if (!character.isWhitespace() && isLast) ends += index + 1
    }
    return ends.toIntArray()
}

internal fun tiltOf(index: Int, tilt: Float): Float {
    val turn = index * 2 % TURNS - TURNS / 2
    return tilt * turn / (TURNS / 2)
}

internal fun stepOf(current: Int, by: Int, total: Int): Int {
    if (total <= 0) return 0
    return (current + by).mod(total)
}
