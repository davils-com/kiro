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

package com.davils.kiro.ui.code.highlight

/**
 * A part of a line of code that a [CodeLanguage] recognised.
 *
 * @property kind what the part is.
 * @property start the index of its first character in the line.
 * @property end the index after its last character.
 * @throws IllegalArgumentException if the part starts before the line or ends before it starts.
 * @since 1.0.0
 */
public class CodeToken(public val kind: TokenKind, public val start: Int, public val end: Int) {
    init {
        require(start in 0..end) { "A token needs a start between 0 and its end." }
    }

    override fun equals(other: Any?): Boolean =
        other is CodeToken && kind == other.kind && start == other.start && end == other.end

    override fun hashCode(): Int = listOf(kind, start, end).hashCode()

    override fun toString(): String = "CodeToken(kind=$kind, start=$start, end=$end)"
}
