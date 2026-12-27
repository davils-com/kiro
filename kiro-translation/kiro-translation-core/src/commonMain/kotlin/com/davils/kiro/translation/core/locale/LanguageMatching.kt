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

package com.davils.kiro.translation.core.locale

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What a negotiation knows about the languages of an application beyond their tags, taken from CLDR by the translation
 * compiler.
 *
 * Immutable and thread-safe.
 *
 * @param likely the likely script and region of a language or a language with a region, such as `zh-TW=Hant-TW`, also
 *   of a language in [matches] that is usually written in another script than the offered one.
 * @param aliases the languages that go by another tag, such as `iw=he`.
 * @param matches the languages whose speakers understand an offered one, the closest first, such as `gsw=de`.
 * @param parents the regions that follow a wider one, such as `es-MX=es-419`.
 * @since 1.0.0
 */
@DavilsInternal
public class LanguageMatching(likely: String, aliases: String, matches: String, parents: String) {
    internal val likely: Map<String, String> = entriesOf(likely).toMap()

    internal val aliases: Map<String, String> = entriesOf(aliases).toMap()

    internal val matches: Map<String, List<String>> = entriesOf(matches)
        .groupBy(keySelector = { (desired, _) -> desired }, valueTransform = { (_, offered) -> offered })

    internal val parents: Map<String, String> = entriesOf(parents).toMap()

    override fun toString(): String = "LanguageMatching(likely=${likely.size}, aliases=${aliases.size}, " +
        "matches=${matches.size}, parents=${parents.size})"

    private fun entriesOf(text: String): List<Pair<String, String>> {
        val entries = text.split(' ').filter(String::isNotEmpty)
        return entries.map { entry -> entry.substringBefore('=') to entry.substringAfter('=') }
    }
}
