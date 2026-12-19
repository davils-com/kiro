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

package com.davils.kiro.translation.compiler.source

import com.davils.kiro.translation.compiler.diagnostic.Place

internal class SourceText(
    val path: List<String>,
    val text: String,
    val comment: List<String>,
    val keyPlace: Place,
    private val lines: List<Place>,
) {
    val key: String get() = path.joinToString(".")

    fun placeOf(offset: Int): Place {
        val before = text.take(offset)
        val line = before.count { character -> character == '\n' }
        val column = offset - (before.lastIndexOf('\n') + 1)
        val start = lines.getOrNull(line) ?: lines.last()
        return start.copy(column = start.column + column)
    }
}
