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

package com.davils.kiro.gradle.glyph.font

private const val HEADER: Int = 3

internal class FontIndex(private val bytes: FontBytes) {
    val count: Int = bytes.unsigned(0)

    private val offsetSize = bytes.byte(2)

    val end: Int = (HEADER + (count + 1) * offsetSize - 1 + offsetOf(count)).takeIf { count > 0 } ?: 2

    operator fun get(index: Int): FontEntry {
        val data = HEADER + (count + 1) * offsetSize - 1
        val from = offsetOf(index)
        return FontEntry(bytes = bytes.at(data + from), length = offsetOf(index + 1) - from)
    }

    private fun offsetOf(index: Int): Int = bytes.offset(offset = HEADER + index * offsetSize, size = offsetSize)
}
