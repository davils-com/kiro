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

package com.davils.kiro.ui.ai.sources

private const val REPLACEMENT: Char = '\uFFFD'

private val skipped: Set<Char> = setOf('\t', '\n', '\r')
private val invisible: Set<CharCategory> = setOf(
    CharCategory.CONTROL,
    CharCategory.FORMAT,
    CharCategory.LINE_SEPARATOR,
    CharCategory.PARAGRAPH_SEPARATOR,
)

internal fun addressTextOf(address: String): String {
    val read = address.trim { char -> char <= ' ' || char.isWhitespace() }.filterNot { char -> char in skipped }
    return read.map { char -> REPLACEMENT.takeIf { char.category in invisible } ?: char }.joinToString("")
}
