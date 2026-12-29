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

package com.davils.kiro.translation.core.search

/**
 * Where and how well a text matches a [TextSearch].
 *
 * @property rank how well it matches.
 * @property range the characters of the text that match, such as to highlight them.
 * @since 1.0.0
 */
public class TextMatch internal constructor(public val rank: MatchRank, public val range: IntRange) {
    override fun equals(other: Any?): Boolean = other is TextMatch && rank == other.rank && range == other.range

    override fun hashCode(): Int = listOf(rank, range).hashCode()

    override fun toString(): String = "TextMatch($rank, $range)"
}
