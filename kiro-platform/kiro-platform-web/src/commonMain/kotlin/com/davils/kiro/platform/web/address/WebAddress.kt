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

package com.davils.kiro.platform.web.address

/**
 * The address of a page, read strictly: what a browser would have to repair is no address.
 *
 * There is no user name or password in an address, no control character and no letter outside of ASCII, no backslash
 * before the first question mark or hash, and it has at most 8,192 characters. An engine hands on addresses in this
 * form, so apart from longer ones nothing is refused that it would load as it stands.
 *
 * @property origin where the page comes from.
 * @property path everything after the origin, from the slash on, or an empty text.
 * @since 1.0.0
 */
public class WebAddress internal constructor(public val origin: WebOrigin, public val path: String) {
    override fun equals(other: Any?): Boolean = other is WebAddress && origin == other.origin && path == other.path

    override fun hashCode(): Int = listOf(origin, path).hashCode()

    /**
     * Writes the address the way it is loaded.
     *
     * @return the address.
     * @since 1.0.0
     */
    override fun toString(): String = "$origin$path"

    /**
     * Reads addresses.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val LONGEST: Int = 8_192
        private const val STARTS: String = "/?#"

        /**
         * Reads an address.
         *
         * @param text the address, such as `https://docs.example.com/start`.
         * @return the address, or `null` when it is not one of a page or a browser would have to repair it.
         * @since 1.0.0
         */
        public fun parse(text: String): WebAddress? {
            val place = text.substringBefore('?').substringBefore('#')
            val isWritten = text.length <= LONGEST && text.all { character -> character in '!'..'~' }
            val isPlain = isWritten && '\\' !in place
            val scheme = text.substringBefore(delimiter = "://", missingDelimiterValue = "")
            if (!isPlain || scheme.isEmpty()) return null
            val rest = text.substring(scheme.length + "://".length)
            val end = rest.indexOfAny(STARTS.toCharArray()).takeIf { index -> index >= 0 } ?: rest.length
            val origin = WebOrigin.parse("$scheme://${rest.take(end)}")
            return origin?.let { found -> WebAddress(origin = found, path = rest.drop(end)) }
        }
    }
}
