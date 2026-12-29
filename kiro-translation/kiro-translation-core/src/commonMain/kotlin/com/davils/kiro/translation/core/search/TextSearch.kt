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

import com.davils.kiro.translation.core.search.internal.FoldedText

/**
 * Finds texts the way a reader does: neither the case nor the accents of a letter count, so `grosse` finds `Größe`
 * and `resume` finds `Résumé`, in every language and without knowing which one it is.
 *
 * Immutable and thread-safe.
 *
 * @param query what is searched for; the spaces around it do not count.
 * @since 1.0.0
 */
public class TextSearch(query: String) {
    private val needle: String = FoldedText(query.trim()).value

    /**
     * Whether nothing is searched for, because the query is blank.
     *
     * @since 1.0.0
     */
    public val isEmpty: Boolean get() = needle.isEmpty()

    /**
     * Returns where [text] matches best.
     *
     * @param text the text.
     * @return the match, or `null` if the text does not match or nothing is searched for.
     * @since 1.0.0
     */
    public fun find(text: String): TextMatch? {
        if (isEmpty) return null
        val folded = FoldedText(text)
        val best = startsIn(folded.value).minByOrNull { start -> rankOf(text = folded.value, start = start) }
        return best?.let { start ->
            val range = folded.rangeOf(start = start, length = needle.length)
            TextMatch(rank = rankOf(text = folded.value, start = start), range = range)
        }
    }

    /**
     * Returns the items that match, the best first; items that match equally well keep their order.
     *
     * @param T the type of the items.
     * @param items the items.
     * @param texts returns the texts of an item, of which the best match counts.
     * @return the items that match, or all [items] as they are if nothing is searched for.
     * @since 1.0.0
     */
    public fun <T> rank(items: List<T>, texts: (item: T) -> List<String>): List<T> {
        if (isEmpty) return items
        val ranked = items.mapNotNull { item -> bestOf(texts(item))?.let { rank -> item to rank } }
        return ranked.sortedBy { (_, rank) -> rank }.map { (item, _) -> item }
    }

    /**
     * Shows whether something is searched for, never what.
     *
     * @return the search as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TextSearch(empty=$isEmpty)"

    private fun bestOf(texts: List<String>): MatchRank? = texts.mapNotNull { text -> find(text)?.rank }.minOrNull()

    private fun startsIn(text: String): Sequence<Int> {
        val starts = generateSequence(text.indexOf(needle)) { start ->
            text.indexOf(string = needle, startIndex = start + 1)
        }
        return starts.takeWhile { start -> start >= 0 }
    }

    private fun rankOf(text: String, start: Int): MatchRank {
        val isWordStart = text.getOrNull(start - 1)?.isLetterOrDigit() != true
        val ranks = listOf(
            MatchRank.Exact to (text == needle),
            MatchRank.Prefix to (start == 0),
            MatchRank.Word to isWordStart,
        )
        return ranks.firstOrNull { (_, isMet) -> isMet }?.first ?: MatchRank.Inside
    }
}
