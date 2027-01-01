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

package com.davils.kiro.platform.terminal.command.internal

private const val FIRST_MARK: Char = '\u202A'

private const val LAST_MARK: Char = '\u202E'

private const val FIRST_ISOLATE: Char = '\u2066'

private const val LAST_ISOLATE: Char = '\u2069'

internal object PlainTexts {
    fun line(text: String, limit: Int): String {
        val kept = text.take(limit).filterNot { char -> char.isISOControl() || isDirection(char) }
        return kept.trim()
    }

    fun lines(text: String, limit: Int): String {
        val kept = text.take(limit).filterNot { char -> isHidden(char) || isDirection(char) }
        return kept.trim()
    }

    private fun isHidden(char: Char): Boolean = char.isISOControl() && char != '\n' && char != '\t'

    private fun isDirection(char: Char): Boolean =
        char in FIRST_MARK..LAST_MARK || char in FIRST_ISOLATE..LAST_ISOLATE || char == '\u200E' || char == '\u200F'
}
