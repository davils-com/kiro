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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Immutable
import com.davils.kore.core.collection.immutableSet

/**
 * Which links of a document can be followed. A link that is not allowed is shown as the text it has.
 *
 * Links inside the document, such as `#installation`, always work. An address that starts with two slashes, that hides
 * control characters, or that starts or ends with white space is never allowed.
 *
 * @param schemes the allowed schemes, such as `https`, in any case.
 * @property isRelativeAllowed whether addresses without a scheme are allowed, such as `guide/start.md`, which only the
 *   application can resolve.
 * @since 1.0.0
 */
@Immutable
public class LinkPolicy(schemes: Set<String>, public val isRelativeAllowed: Boolean = false) {
    /**
     * The allowed schemes in lower case.
     *
     * @since 1.0.0
     */
    public val schemes: Set<String> = schemes.map { scheme -> scheme.lowercase() }.immutableSet()

    /**
     * Checks the address of a link.
     *
     * @param destination the address.
     * @return whether the link can be followed.
     * @since 1.0.0
     */
    public fun allows(destination: String): Boolean {
        val ends = listOfNotNull(destination.firstOrNull(), destination.lastOrNull())
        val isBare = ends.none { end -> end.isWhitespace() || end == MARK }
        val isClean = isBare && destination.none { character -> character.isISOControl() }
        val scheme = destination.substringBefore(delimiter = ':', missingDelimiterValue = "")
        val isAbsolute = scheme.isNotEmpty() && scheme.none { character -> character in ENDS }
        if (isAbsolute) return isClean && scheme.lowercase() in schemes
        val isForeign = destination.length > 1 && destination.take(2).all { character -> character in SLASHES }
        return isClean && isRelativeAllowed && destination.isNotEmpty() && !isForeign
    }

    override fun equals(other: Any?): Boolean =
        other is LinkPolicy && schemes == other.schemes && isRelativeAllowed == other.isRelativeAllowed

    override fun hashCode(): Int = listOf(schemes, isRelativeAllowed).hashCode()

    override fun toString(): String = "LinkPolicy(schemes=$schemes, isRelativeAllowed=$isRelativeAllowed)"

    /**
     * Holds the default policy.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val MARK: Char = '\uFEFF'
        private const val ENDS: String = "/?#\\"
        private const val SLASHES: String = "/\\"

        /**
         * Allows web pages and mail addresses.
         *
         * @since 1.0.0
         */
        public val Default: LinkPolicy = LinkPolicy(setOf("https", "http", "mailto"))
    }
}
