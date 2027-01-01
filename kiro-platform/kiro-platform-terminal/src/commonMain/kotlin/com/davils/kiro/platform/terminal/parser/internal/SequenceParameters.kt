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

package com.davils.kiro.platform.terminal.parser.internal

private const val MOST: Int = 256

private const val LARGEST: Int = 0xFF_FFFF

private const val BASE: Int = 10

internal class SequenceParameters {
    private val values: IntArray = IntArray(MOST)
    private val subs: BooleanArray = BooleanArray(MOST)
    private var isStarted: Boolean = false
    private var isFull: Boolean = false

    var count: Int = 0
        private set

    fun clear() {
        count = 0
        isStarted = false
        isFull = false
    }

    fun digit(digit: Int) {
        if (!isStarted) start(isSubParameter = false)
        if (isFull) return
        val old = values[count - 1].coerceAtLeast(0)
        values[count - 1] = (old * BASE + digit).coerceAtMost(LARGEST)
    }

    fun separate(isSubParameter: Boolean) {
        if (!isStarted) start(isSubParameter = false)
        start(isSubParameter)
    }

    fun raw(index: Int): Int = values.getOrNull(index)?.takeIf { index < count } ?: NONE

    fun isSubParameter(index: Int): Boolean = index < count && subs[index]

    fun number(index: Int, default: Int): Int = raw(index).takeIf { value -> value >= 0 } ?: default

    fun count(index: Int): Int = number(index = index, default = 1).coerceAtLeast(1)

    fun groupEnd(index: Int): Int {
        var end = index + 1
        while (end < count && subs[end]) end += 1
        return end
    }

    private fun start(isSubParameter: Boolean) {
        isStarted = true
        isFull = count == MOST
        if (isFull) return
        values[count] = NONE
        subs[count] = isSubParameter
        count += 1
    }

    companion object {
        const val NONE: Int = -1
    }
}
