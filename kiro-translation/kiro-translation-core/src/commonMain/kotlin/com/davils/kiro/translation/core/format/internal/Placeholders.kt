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

package com.davils.kiro.translation.core.format.internal

private const val FIRST: String = "{0}"

private const val SECOND: String = "{1}"

internal object Placeholders {
    fun fill(pattern: String, value: String): String = pattern.replace(oldValue = FIRST, newValue = value)

    fun fill(pattern: String, first: String, second: String): String {
        val (before, after) = split(pattern = pattern, placeholder = FIRST)
        val start = before.replace(oldValue = SECOND, newValue = second)
        return start + first + after.replace(oldValue = SECOND, newValue = second)
    }

    private fun split(pattern: String, placeholder: String): Pair<String, String> =
        pattern.substringBefore(placeholder) to pattern.substringAfter(
            delimiter = placeholder,
            missingDelimiterValue = "",
        )
}
