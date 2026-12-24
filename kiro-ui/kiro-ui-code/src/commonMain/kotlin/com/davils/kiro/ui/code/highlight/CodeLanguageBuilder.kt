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

import com.davils.kiro.ui.code.highlight.internal.Grammar
import com.davils.kiro.ui.code.highlight.internal.GrammarLanguage
import com.davils.kiro.ui.code.highlight.internal.Region
import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes a language for [codeLanguage]: its comments, its texts and its words.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class CodeLanguageBuilder internal constructor(private val name: String) {
    private val aliases = mutableSetOf<String>()
    private val regions = mutableListOf<Region>()
    private val keywords = mutableSetOf<String>()
    private val types = mutableSetOf<String>()
    private val wordCharacters = mutableSetOf('_')

    /**
     * Whether the case of a keyword counts, which it does by default.
     *
     * @since 1.0.0
     */
    public var isCaseSensitive: Boolean = true

    /**
     * Whether a word that starts with a capital letter is the name of a type, which it is by default.
     *
     * @since 1.0.0
     */
    public var areCapitalsTypes: Boolean = true

    /**
     * What starts an annotation or a variable, such as `@`, or `null` for a language without them.
     *
     * @since 1.0.0
     */
    public var annotationMark: Char? = null

    /**
     * What follows a key, such as `:`, or `null` for a language without keys.
     *
     * @since 1.0.0
     */
    public var keySeparator: Char? = null

    /**
     * Adds other names of the language.
     *
     * @param names the names, in lower case.
     * @since 1.0.0
     */
    public fun aliases(vararg names: String) {
        aliases += names
    }

    /**
     * Adds words the language reserves.
     *
     * @param words the words, separated by spaces.
     * @since 1.0.0
     */
    public fun keywords(words: String) {
        keywords += words.split(' ')
    }

    /**
     * Adds names of types that do not start with a capital letter, such as `int`.
     *
     * @param words the names, separated by spaces.
     * @since 1.0.0
     */
    public fun types(words: String) {
        types += words.split(' ')
    }

    /**
     * Adds characters that belong to a word besides letters, digits and the underscore.
     *
     * @param characters the characters, such as `-`.
     * @since 1.0.0
     */
    public fun wordCharacters(characters: String) {
        wordCharacters += characters.toList()
    }

    /**
     * Adds a comment that ends with its line.
     *
     * @param open what starts it.
     * @param isAfterSpace whether it only starts at the start of a line or after a space, as `#` does in a shell.
     * @since 1.0.0
     */
    public fun lineComment(open: String, isAfterSpace: Boolean = false) {
        val start = RegionStart.AfterSpace.takeIf { isAfterSpace } ?: RegionStart.Anywhere
        region(kind = TokenKind.Comment, open = open, close = null, start = start)
    }

    /**
     * Adds a comment that may span several lines.
     *
     * @param open what starts it.
     * @param close what ends it.
     * @param isNested whether a comment inside it needs an end of its own.
     * @since 1.0.0
     */
    public fun blockComment(open: String, close: String, isNested: Boolean = false) {
        regions += Region(
            open = open,
            close = close,
            kind = TokenKind.Comment,
            isNested = isNested,
            isMultiline = true,
        )
    }

    /**
     * Adds a text between two marks. Of two marks that start alike, such as `"` and three of them, the longer one wins.
     *
     * @param mark what starts and ends it.
     * @param escape what takes the meaning from the next character, or `null` for a text without escapes.
     * @param isMultiline whether it may span several lines.
     * @since 1.0.0
     */
    public fun text(mark: String, escape: Char? = '\\', isMultiline: Boolean = false) {
        regions += Region(open = mark, close = mark, kind = TokenKind.Text, escape = escape, isMultiline = isMultiline)
    }

    /**
     * Adds a part of a line of any kind.
     *
     * @param kind what the part is.
     * @param open what starts it.
     * @param close what ends it, or `null` for the end of the line.
     * @param start where in a line it may start.
     * @since 1.0.0
     */
    public fun region(
        kind: TokenKind,
        open: String,
        close: String? = null,
        start: RegionStart = RegionStart.Anywhere,
    ) {
        regions += Region(open = open, close = close, kind = kind, start = start)
    }

    internal fun build(): CodeLanguage {
        require(name.isNotEmpty() && name == name.lowercase()) { "The name of a language is in lower case." }
        require(regions.all { region -> region.open.isNotEmpty() && region.close != "" }) {
            "A part of a line needs a mark that is not empty."
        }
        val grammar = Grammar(
            regions = regions.sortedByDescending { region -> region.open.length },
            keywords = keywords.mapTo(mutableSetOf(), ::folded),
            types = types.mapTo(mutableSetOf(), ::folded),
            wordCharacters = wordCharacters.toSet(),
            isCaseSensitive = isCaseSensitive,
            areCapitalsTypes = areCapitalsTypes,
            annotationMark = annotationMark,
            keySeparator = keySeparator,
        )
        return GrammarLanguage(name = name, aliases = aliases.toSet(), grammar = grammar)
    }

    private fun folded(word: String): String = word.takeIf { isCaseSensitive } ?: word.lowercase()
}

/**
 * Describes a language whose code can be highlighted.
 *
 * @param name the name of the language, in lower case.
 * @param describe names its comments, its texts and its words.
 * @return the language.
 * @throws IllegalArgumentException if the name is empty or not in lower case, or a mark is empty.
 * @since 1.0.0
 */
public fun codeLanguage(name: String, describe: CodeLanguageBuilder.() -> Unit): CodeLanguage {
    val builder = CodeLanguageBuilder(name)
    builder.describe()
    return builder.build()
}
