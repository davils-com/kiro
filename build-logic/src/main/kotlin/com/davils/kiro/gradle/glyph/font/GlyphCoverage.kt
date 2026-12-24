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

private const val RANGE_SIZE: Int = 6
private const val FIRST_ENTRY: Int = 4

internal object GlyphCoverage {
    fun read(table: FontBytes): List<Int> {
        val count = table.unsigned(2)
        val isList = table.unsigned(0) == 1
        if (isList) return List(count) { index -> table.unsigned(FIRST_ENTRY + index * 2) }
        return (0 until count).map { index -> table.at(FIRST_ENTRY + index * RANGE_SIZE) }
            .flatMap { range -> range.unsigned(0)..range.unsigned(2) }
    }
}
