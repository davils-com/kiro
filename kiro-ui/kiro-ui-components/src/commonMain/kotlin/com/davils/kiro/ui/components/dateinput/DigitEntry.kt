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

package com.davils.kiro.ui.components.dateinput

private const val BASE: Int = 10

internal class DigitEntry(val buffer: String, private val range: IntRange) {
    private val number: Int? get() = buffer.toIntOrNull()

    val value: Int? get() = number?.takeIf { typed -> typed in range }

    val isDone: Boolean
        get() {
            val typed = value ?: return false
            return buffer.length == widthOf(range) || typed * BASE > range.last
        }

    fun typed(digit: Int): DigitEntry {
        val joined = buffer + digit
        val isFitting = joined.length <= widthOf(range) && joined.toInt() <= range.last
        return DigitEntry(buffer = joined.takeIf { isFitting } ?: digit.toString(), range = range)
    }

    private fun widthOf(range: IntRange): Int = range.last.toString().length
}
