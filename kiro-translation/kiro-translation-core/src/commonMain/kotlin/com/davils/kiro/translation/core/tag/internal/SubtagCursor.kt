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

package com.davils.kiro.translation.core.tag.internal

internal class SubtagCursor(private val subtags: List<String>) {
    private var position: Int = 0

    val peek: String? get() = subtags.getOrNull(position)

    val isAtEnd: Boolean get() = position == subtags.size

    fun takeIf(matches: (String) -> Boolean): String? {
        val subtag = peek?.takeIf(matches) ?: return null
        position++
        return subtag
    }

    fun takeGroup(isHead: (String) -> Boolean, isPart: (String) -> Boolean): List<String> {
        val rest = subtags.drop(position)
        val parts = rest.drop(1).takeWhile(isPart)
        val isGroup = rest.firstOrNull()?.let(isHead) == true && parts.isNotEmpty()
        val group = (rest.take(1) + parts).takeIf { isGroup }.orEmpty()
        position += group.size
        return group
    }

    fun takeWhile(matches: (String) -> Boolean): List<String> {
        val taken = subtags.drop(position).takeWhile(matches)
        position += taken.size
        return taken
    }
}
