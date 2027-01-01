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

private const val PREFIX_SHIFT: Int = 16

private const val INTERMEDIATE_SHIFT: Int = 8

internal class SequenceHeader {
    var prefix: Int = 0
    var intermediate: Int = 0
    var final: Int = 0

    val key: Int get() = keyOf(prefix = prefix, intermediate = intermediate, final = final)

    fun clear() {
        prefix = 0
        intermediate = 0
        final = 0
    }

    companion object {
        fun keyOf(prefix: Int, intermediate: Int, final: Int): Int =
            prefix shl PREFIX_SHIFT or (intermediate shl INTERMEDIATE_SHIFT) or final

        fun keyOf(text: String): Int {
            val final = text.last().code
            val prefix = text.firstOrNull { char -> char in "<=>?" }
            val intermediate = text.dropLast(1).lastOrNull { char -> char in ' '..'/' }
            return keyOf(prefix = prefix?.code ?: 0, intermediate = intermediate?.code ?: 0, final = final)
        }
    }
}
