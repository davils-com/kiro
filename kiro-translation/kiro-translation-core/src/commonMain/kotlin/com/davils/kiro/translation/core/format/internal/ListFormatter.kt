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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.format.ListStyle
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kore.core.annotation.DavilsInternal

private const val DEFAULT_PATTERN: String = "{0}, {1}"

private const val PAIR: Int = 2

internal class ListFormatter(private val data: LocaleData, private val language: String) {
    fun list(items: List<String>, style: ListStyle): String {
        require(items.size <= Limits.MAX_LIST_ITEMS) { "A list has at most ${Limits.MAX_LIST_ITEMS} items" }
        val prefix = "l.${style.kind.key}.${style.width.key}"
        if (items.size <= 1) return items.firstOrNull().orEmpty()
        val (second, last) = items.takeLast(PAIR)
        val pair = joined(key = "$prefix.2", first = second, second = last)
        return pair.takeIf { items.size == PAIR } ?: chained(
            prefix = prefix,
            items = items,
            second = second,
            last = last,
        )
    }

    private fun chained(prefix: String, items: List<String>, second: String, last: String): String {
        val end = joined(key = "$prefix.end", first = second, second = last)
        val middle = items.drop(1).dropLast(PAIR)
        val tail = middle.foldRight(end) { item, rest -> joined(key = "$prefix.middle", first = item, second = rest) }
        return joined(key = "$prefix.start", first = items.first(), second = tail)
    }

    private fun joined(key: String, first: String, second: String): String {
        val pattern = data.find(key) ?: DEFAULT_PATTERN
        val spoken = Euphony.adapted(pattern = pattern, language = language, next = second)
        return Placeholders.fill(pattern = spoken, first = first, second = second)
    }
}
