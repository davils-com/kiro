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

package com.davils.kiro.platform.terminal.picture.kitty.internal

private const val MOST: Int = 64

private const val LARGEST: Long = 0xFFFF_FFFFL

private const val MOST_PIXELS: Long = 1_000_000

internal class KittyKeys(text: String) {
    private val values: Map<String, String> = text.split(',', limit = MOST).associate { part ->
        part.substringBefore('=') to part.substringAfter(delimiter = '=', missingDelimiterValue = "")
    }

    val isSilent: Boolean get() = number("q") == 2L

    val isOkSilent: Boolean get() = number("q") == 1L

    val isOpen: Boolean get() = number("m") == 1L

    fun letter(key: String, default: Char): Char = values[key]?.singleOrNull() ?: default

    fun has(key: String): Boolean = key in values

    fun number(key: String): Long = values[key]?.toLongOrNull()?.takeIf { value -> value in 0..LARGEST } ?: 0

    fun pixels(key: String): Int = minOf(a = number(key), b = MOST_PIXELS).toInt()

    fun signed(key: String): Int = values[key]?.toIntOrNull() ?: 0
}
