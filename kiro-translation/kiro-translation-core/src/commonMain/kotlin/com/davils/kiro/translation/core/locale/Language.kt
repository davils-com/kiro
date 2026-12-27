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

package com.davils.kiro.translation.core.locale

import com.davils.kiro.translation.core.plural.PluralCategory
import com.davils.kiro.translation.core.plural.PluralRules
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

private const val RIGHT_TO_LEFT: String = "rtl"

/**
 * A language or a dialect an application offers, with the data of its formats.
 *
 * The translation compiler creates the languages of an application; code does not. Two languages are equal when their
 * tags are.
 *
 * Immutable and thread-safe.
 *
 * @property tag the tag of the language, such as `de-AT`.
 * @property fallback the language its texts are taken from where it has none of its own, or `null` for none.
 * @property isDraft whether its translation was not reviewed yet.
 * @param data the formats of the language.
 * @param regions the formats of the language in the regions it knows.
 * @since 1.0.0
 */
public class Language @DavilsInternal constructor(
    public val tag: LanguageTag,
    public val fallback: Language?,
    public val isDraft: Boolean,
    internal val data: LocaleData,
    private val regions: Map<String, LocaleData>,
) {
    /**
     * The direction the language is written in.
     *
     * @since 1.0.0
     */
    public val direction: TextDirection
        get() = TextDirection.RightToLeft.takeIf { data.find("dir") == RIGHT_TO_LEFT } ?: TextDirection.LeftToRight

    /**
     * The name of the language in itself, such as `Deutsch`.
     *
     * @since 1.0.0
     */
    public val nativeName: String get() = data.find("name.$tag") ?: tag.toString()

    internal val script: String? get() = tag.script ?: data.find("script")

    internal val cardinals: PluralRules by lazy { rulesOf("pl.c.") }

    internal val ordinals: PluralRules by lazy { rulesOf("pl.o.") }

    internal fun dataOf(region: String?): LocaleData = regions[region] ?: data

    override fun equals(other: Any?): Boolean = other is Language && tag == other.tag

    override fun hashCode(): Int = tag.hashCode()

    override fun toString(): String = tag.toString()

    private fun rulesOf(prefix: String): PluralRules {
        val rules = PluralCategory.entries.mapNotNull { category ->
            val condition = data.find(prefix + category.id)?.ifEmpty { null }
            condition?.let { found -> category to found }
        }
        return PluralRules.of(rules.toMap())
    }

    /**
     * Holds the language of nobody.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * No language, `und`: every message shows the text it was written with, and the formats are those of ASCII.
         *
         * @since 1.0.0
         */
        public val Root: Language = Language(
            tag = LanguageTag(language = "und"),
            fallback = null,
            isDraft = false,
            data = LocaleData(parent = null, text = ""),
            regions = emptyMap(),
        )
    }
}
