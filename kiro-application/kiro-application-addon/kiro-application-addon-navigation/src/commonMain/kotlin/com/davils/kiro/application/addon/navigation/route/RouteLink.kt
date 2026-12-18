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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.internal.canonicalTextOf
import com.davils.kiro.application.addon.navigation.route.internal.linkPartsOf
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.collection.immutableMap
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.fold

/**
 * The path and the query of a link inside the application, such as `/servers/3?tab=logs`, decoded and checked.
 *
 * A link is written in one canonical form, [text]: every byte but the unreserved characters `A`–`Z`, `a`–`z`,
 * `0`–`9`, `-`, `.`, `_` and `~` percent-encoded in upper case, the query parameters sorted by name. It is parsed
 * strictly and within [Limits] before any other work: a link that is too long, has too many segments or query
 * parameters, an empty, `.` or `..` segment, a `/` or `\` encoded into a segment, a control character such as `%00`,
 * a malformed escape, bytes that are no UTF-8, a raw character that must be encoded, a duplicate or unnamed query
 * parameter or a fragment is refused with its [LinkRefusal], never repaired.
 *
 * Immutable and thread-safe. A link holds values of a route, so its `toString` shows only how many segments and query
 * parameters it has; read [text] where the link is meant to be shown.
 *
 * @property text the link in its canonical form, starting with `/`.
 * @since 1.0.0
 */
public class RouteLink private constructor(
    segments: List<String>,
    query: Map<String, String>,
    public val text: String,
) {
    /**
     * The decoded segments of the path; empty for the root.
     *
     * @since 1.0.0
     */
    public val segments: List<String> = segments.immutableList()

    /**
     * The decoded parameters of the query, by name.
     *
     * @since 1.0.0
     */
    public val query: Map<String, String> = query.immutableMap()

    /**
     * Compares the canonical form of the links.
     *
     * @param other the object to compare with.
     * @return whether [other] is the same link.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is RouteLink && other.text == text

    /**
     * Hashes the canonical form of the link.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = text.hashCode()

    /**
     * Shows how many segments and query parameters the link has, never their values.
     *
     * @return the link as text.
     * @since 1.0.0
     */
    override fun toString(): String = "RouteLink(segments=${segments.size}, query=${query.size})"

    /**
     * Parses and builds links.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Parses [text], a path starting with `/` and an optional query, as described at [RouteLink].
         *
         * A link that is valid but not canonical, such as one with lower-case escapes or a raw `!`, is accepted and
         * written canonically in [RouteLink.text]; it is refused when that canonical form exceeds
         * [Limits.MAX_PATH_LENGTH].
         *
         * @param text the link, which may come from an attacker.
         * @return the link, or why it was refused.
         * @since 1.0.0
         */
        public fun parse(text: String): Outcome<RouteLink, LinkRefusal> = linkPartsOf(text).fold(
            onSuccess = { parts -> of(segments = parts.segments, query = parts.query) },
            onFailure = { refusal -> Outcome.Failure(refusal) },
        )

        /**
         * Builds the link of decoded [segments] and [query] parameters, with the same rules as [parse].
         *
         * @param segments the decoded segments of the path; empty for the root.
         * @param query the decoded query parameters by name, each name in lower case such as `tab` or `sort-by`.
         * @return the link, or why it was refused.
         * @since 1.0.0
         */
        public fun of(
            segments: List<String>,
            query: Map<String, String> = emptyMap(),
        ): Outcome<RouteLink, LinkRefusal> = canonicalTextOf(segments = segments, query = query).fold(
            onSuccess = { text -> Outcome.Success(RouteLink(segments = segments, query = query, text = text)) },
            onFailure = { refusal -> Outcome.Failure(refusal) },
        )
    }
}
