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

package com.davils.kiro.translation.data

import com.davils.kiro.translation.data.internal.Resources

private const val ROOT: String = "und"

/**
 * The data of CLDR, as the build of Kiro took it from a pinned release: a text of lines `key=value` for every locale,
 * which holds what the locale changes against its parent.
 *
 * Immutable and thread-safe. It reads its resources on their first use and never touches the network.
 *
 * @since 1.0.0
 */
public class LocaleDatabase {
    private val parents: Map<String, String> by lazy { Resources.entries("cldr/parents.txt").toMap() }

    /**
     * The tags of every locale, the root `und` among them.
     *
     * @since 1.0.0
     */
    public val locales: Set<String> get() = parents.keys + ROOT

    /**
     * The likely script and region of a language, such as `zh-Hant-TW` for `zh-TW`.
     *
     * @since 1.0.0
     */
    public val likely: Map<String, String> by lazy { Resources.entries("cldr/likely.txt").toMap() }

    /**
     * The wider region a regional language follows, such as `es-419` for `es-MX`.
     *
     * @since 1.0.0
     */
    public val regions: Map<String, String> by lazy { Resources.entries("cldr/regions.txt").toMap() }

    /**
     * The languages that go by another tag, such as `he` for `iw`.
     *
     * @since 1.0.0
     */
    public val aliases: Map<String, String> by lazy { Resources.entries("cldr/aliases.txt").toMap() }

    /**
     * The languages whose speakers understand another one, such as `gsw` to `de`, the closest first.
     *
     * @since 1.0.0
     */
    public val matches: List<Pair<String, String>> by lazy { Resources.entries("cldr/matches.txt") }

    /**
     * The license of the data.
     *
     * @since 1.0.0
     */
    public val license: String by lazy { Resources.text("cldr/LICENSE") }

    /**
     * Returns the locale another one inherits from.
     *
     * @param tag the tag of a locale.
     * @return the tag of its parent, or `null` for the root and for a tag CLDR does not know.
     * @since 1.0.0
     */
    public fun parentOf(tag: String): String? = parents[tag]

    /**
     * Returns the formats of a locale.
     *
     * @param tag the tag of one of [locales].
     * @return the lines in which it differs from its parent.
     * @throws IllegalArgumentException if CLDR does not know [tag].
     * @since 1.0.0
     */
    public fun formatsOf(tag: String): String = Resources.text("cldr/locales/${known(tag)}.txt")

    /**
     * Returns the names of languages, scripts and regions in a locale, its parents included.
     *
     * @param tag the tag of one of [locales].
     * @return the names by keys such as `language.de`, `region.at` and `script.hant`.
     * @throws IllegalArgumentException if CLDR does not know [tag].
     * @since 1.0.0
     */
    public fun namesOf(tag: String): Map<String, String> {
        val parent = parentOf(tag)
        val inherited = parent?.let(::namesOf).orEmpty()
        val own = Resources.entries("cldr/names/${known(tag)}.txt")
        val names = inherited + own
        return names.filterValues(String::isNotEmpty)
    }

    override fun toString(): String = "LocaleDatabase(locales=${locales.size})"

    private fun known(tag: String): String {
        require(tag in locales) { "CLDR has no locale of this name" }
        return tag
    }
}
