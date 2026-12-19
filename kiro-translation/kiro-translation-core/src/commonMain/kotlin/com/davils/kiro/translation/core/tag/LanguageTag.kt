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

package com.davils.kiro.translation.core.tag

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.tag.internal.TagParser
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.text.SafeText

private const val UNICODE: Char = 'u'

private const val KEY_LENGTH: Int = 2

/**
 * A language tag of BCP 47 (RFC 5646), such as `de`, `de-AT`, `zh-Hant-TW`, `sl-nedis` or `de-x-intern`.
 *
 * A tag is well-formed and has its canonical form: the language in lower case, the script in title case, the region in
 * upper case, the extensions ordered by their singleton, an extended language as the language it names, such as `yue`
 * for `zh-yue`, and a tag from before RFC 4646 as its successor, such as `tlh` for `i-klingon`. Whether its subtags are
 * registered is not checked here; the translation compiler does that with the registry of IANA.
 *
 * Immutable and thread-safe.
 *
 * @property language the language, such as `de`, or `und` for none.
 * @property script the script, such as `Hant`, or `null`.
 * @property region the region, such as `AT` or `419`, or `null`.
 * @since 1.0.0
 */
public class LanguageTag internal constructor(
    public val language: String,
    public val script: String? = null,
    public val region: String? = null,
    variants: List<String> = emptyList(),
    extensions: List<TagExtension> = emptyList(),
    privateUse: List<String> = emptyList(),
) {
    /**
     * The variants, such as `1901` or `nedis`, in the order of the tag.
     *
     * @since 1.0.0
     */
    public val variants: List<String> = variants.immutableList()

    /**
     * The extensions, ordered by their singleton.
     *
     * @since 1.0.0
     */
    public val extensions: List<TagExtension> = extensions.immutableList()

    /**
     * The subtags for private use, the ones after `x`.
     *
     * @since 1.0.0
     */
    public val privateUse: List<String> = privateUse.immutableList()

    private val text: String = textOf()

    /**
     * Returns the value of a key of the Unicode extension, such as `arab` for `nu` in `ar-u-nu-arab`.
     *
     * @param key the key, two characters such as `nu` for the digits or `hc` for the hours.
     * @return the value, an empty text for a key without one, or `null` for a key the tag does not have.
     * @since 1.0.0
     */
    public fun unicodeValue(key: String): String? {
        val subtags = extensions.firstOrNull { extension -> extension.singleton == UNICODE }?.subtags.orEmpty()
        val start = subtags.indexOf(key)
        if (start < 0) return null
        val values = subtags.drop(start + 1).takeWhile { subtag -> subtag.length > KEY_LENGTH }
        return values.joinToString("-")
    }

    /**
     * Returns this tag with the language, the script, the region and the variants only.
     *
     * @return the tag without extensions and private use.
     * @since 1.0.0
     */
    public fun withoutExtensions(): LanguageTag =
        LanguageTag(language = language, script = script, region = region, variants = variants)

    override fun equals(other: Any?): Boolean = other is LanguageTag && text == other.text

    override fun hashCode(): Int = text.hashCode()

    override fun toString(): String = text

    private fun textOf(): String {
        val intern = privateUse.takeIf { subtags -> subtags.isNotEmpty() }?.joinToString("-", prefix = "x-")
        val parts = listOfNotNull(language, script, region) + variants + extensions.map(TagExtension::toString)
        return (parts + listOfNotNull(intern)).joinToString("-")
    }

    /**
     * Reads tags.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Reads a tag, in any case and with `-` or `_` between its subtags.
         *
         * @param text the tag, at most [Limits.MAX_TAG_LENGTH] characters.
         * @return the tag in its canonical form.
         * @throws IllegalArgumentException if [text] is no well-formed tag.
         * @since 1.0.0
         */
        public fun of(text: String): LanguageTag =
            requireNotNull(ofOrNull(text)) { "${SafeText.quoted(text)} is no language tag of BCP 47" }

        /**
         * Reads a tag, in any case and with `-` or `_` between its subtags.
         *
         * @param text the tag, at most [Limits.MAX_TAG_LENGTH] characters.
         * @return the tag in its canonical form, or `null` if [text] is no well-formed tag.
         * @since 1.0.0
         */
        public fun ofOrNull(text: String): LanguageTag? {
            if (text.length > Limits.MAX_TAG_LENGTH) return null
            return TagParser.parse(text.replace(oldChar = '_', newChar = '-'))
        }
    }
}
