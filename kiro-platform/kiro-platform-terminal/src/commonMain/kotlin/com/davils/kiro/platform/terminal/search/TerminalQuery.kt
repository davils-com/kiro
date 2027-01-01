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

package com.davils.kiro.platform.terminal.search

/**
 * What to look for in a terminal.
 *
 * @property text the text or the pattern.
 * @property isPattern whether [text] is a regular expression.
 * @property isCaseSensitive whether capital and small letters differ.
 * @property isWholeWord whether only whole words count.
 * @constructor Describes the search.
 * @since 1.0.0
 */
public class TerminalQuery(
    public val text: String,
    public val isPattern: Boolean = false,
    public val isCaseSensitive: Boolean = false,
    public val isWholeWord: Boolean = false,
) {
    internal val regex: Regex? by lazy { compiled() }

    /**
     * Whether it can be searched for: a pattern may be wrong, and nothing is no search.
     *
     * @since 1.0.0
     */
    public val isValid: Boolean get() = regex != null

    /**
     * Compares everything.
     *
     * @param other what to compare with.
     * @return whether both look for the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is TerminalQuery && values() == other.values()

    /**
     * Returns the hash of everything.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows how it looks, never for what.
     *
     * @return the search as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalQuery(length=${text.length}, isPattern=$isPattern)"

    private fun compiled(): Regex? {
        if (text.isEmpty()) return null
        val source = text.takeIf { isPattern } ?: Regex.escape(text)
        val whole = """\b(?:$source)\b""".takeIf { isWholeWord } ?: source
        val options = setOfNotNull(RegexOption.IGNORE_CASE.takeUnless { isCaseSensitive })
        return runCatching { Regex(whole, options) }.getOrNull()
    }

    private fun values(): List<Any> = listOf(text, isPattern, isCaseSensitive, isWholeWord)
}
