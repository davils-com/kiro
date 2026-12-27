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

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.locale.internal.Negotiation
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * The languages an application offers, as the translation compiler creates them from its build.
 *
 * Immutable and thread-safe.
 *
 * @property source the language the application is written in, which has every text.
 * @param all every language, [source] among them.
 * @param matching what CLDR knows about the languages.
 * @since 1.0.0
 */
public class Languages @DavilsInternal constructor(
    public val source: Language,
    all: List<Language>,
    private val matching: LanguageMatching,
) {
    /**
     * Every language, [source] among them, in the order the build declares them.
     *
     * @since 1.0.0
     */
    public val all: List<Language> = all.immutableList()

    /**
     * Returns the language with a tag.
     *
     * @param tag the tag, compared in its canonical form without extensions.
     * @return the language, or `null` if the application does not offer it.
     * @since 1.0.0
     */
    public fun find(tag: LanguageTag): Language? = all.firstOrNull { language ->
        language.tag == tag.withoutExtensions()
    }

    /**
     * Returns the offered language that suits a user best.
     *
     * The first wanted language that has a match wins, as in the lookup of RFC 4647, so a worse match for the first
     * wish goes before an exact one for the second. A match speaks the same language in the same script, or is one the
     * speakers of the wanted language understand according to CLDR, in the script of the wish. A text is never offered
     * in another script, such as `zh-Hans` for `zh-Hant` or for `yue`, which is usually written in the script `Hant`.
     *
     * @param wanted the languages the user wants, the most wanted first; those after
     *   [Limits.MAX_WANTED_LANGUAGES] are ignored.
     * @param isDraftAllowed whether a language whose translation was not reviewed may be returned.
     * @return the language, or `null` if none suits.
     * @since 1.0.0
     */
    public fun negotiate(wanted: List<LanguageTag>, isDraftAllowed: Boolean = false): Language? {
        val offered = all.filter { language -> isDraftAllowed || !language.isDraft }
        val negotiation = Negotiation(offered = offered, matching = matching)
        val considered = wanted.take(Limits.MAX_WANTED_LANGUAGES)
        return considered.firstNotNullOfOrNull(negotiation::languageFor)
    }

    override fun toString(): String = "Languages(source=$source, all=$all)"
}
