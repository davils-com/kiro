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

package com.davils.kiro.platform.terminal.color.internal

private const val RADIX: Int = 16

private const val CHANNELS: Int = 3

private const val BYTE: Int = 0xFF

private const val LONGEST: Int = 4

private const val PREFIX: String = "rgb:"

private const val BITS: Int = 8

internal object ColorNames {
    fun parse(text: String): Int? {
        if (text.startsWith("#")) return hash(text.drop(1))
        val parts = text.removePrefix(PREFIX).split('/')
        val isNamed = text.startsWith(PREFIX) && parts.size == CHANNELS
        return join(parts.map(::channel)).takeIf { isNamed }
    }

    private fun hash(digits: String): Int? {
        val width = digits.length / CHANNELS
        if (width !in 1..LONGEST || digits.length % CHANNELS != 0) return null
        return join(digits.chunked(width).map(::channel))
    }

    private fun channel(digits: String): Int? {
        val hex = digits.takeIf { text -> text.length in 1..LONGEST }?.toIntOrNull(RADIX)
        val value = hex?.takeIf { number -> number >= 0 } ?: return null
        var largest = 1
        repeat(digits.length) { largest *= RADIX }
        return value * BYTE / (largest - 1)
    }

    private fun join(channels: List<Int?>): Int? {
        val known = channels.filterNotNull()
        return known.fold(0) { sum, value -> sum shl BITS or value }.takeIf { known.size == channels.size }
    }
}
