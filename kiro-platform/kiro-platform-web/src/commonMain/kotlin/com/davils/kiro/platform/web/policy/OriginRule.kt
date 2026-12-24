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

package com.davils.kiro.platform.web.policy

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.address.internal.HostNames

/**
 * One origin, or all the hosts below one, which a [WebPolicy] allows.
 *
 * A star stands for one or more names in front of a host: `*.example.com` allows `docs.example.com` and
 * `a.docs.example.com`, but not `example.com`, which needs a rule of its own.
 *
 * @since 1.0.0
 */
public class OriginRule private constructor(private val base: WebOrigin, private val isBelow: Boolean) {
    internal val scheme: String get() = base.scheme

    internal val host: String get() = base.host

    internal val port: Int? get() = base.port

    internal val isWide: Boolean get() = isBelow

    internal val isSecure: Boolean get() = base.isSecure

    /**
     * Checks an origin.
     *
     * @param origin the origin.
     * @return whether this rule covers it.
     * @since 1.0.0
     */
    public fun covers(origin: WebOrigin): Boolean {
        if (!isBelow) return origin == base
        val isSamePlace = origin.scheme == base.scheme && origin.port == base.port
        return isSamePlace && origin.host.endsWith(".${base.host}")
    }

    override fun equals(other: Any?): Boolean = other is OriginRule && base == other.base && isBelow == other.isBelow

    override fun hashCode(): Int = listOf(base, isBelow).hashCode()

    /**
     * Writes the rule the way it is read.
     *
     * @return the rule.
     * @since 1.0.0
     */
    override fun toString(): String {
        if (!isBelow) return base.toString()
        return base.toString().replaceFirst(oldValue = START, newValue = STAR)
    }

    /**
     * Reads rules.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val START: String = "://"
        private const val STAR: String = "$START*."

        /**
         * Reads a rule.
         *
         * @param text the origin, such as `https://docs.example.com`, with a star for every host below one.
         * @return the rule.
         * @throws IllegalArgumentException if this is no origin, or a star stands anywhere but in front of a host with
         *   at least two names, so that nobody allows a whole ending such as `com` by accident.
         * @since 1.0.0
         */
        public fun parse(text: String): OriginRule {
            val isBelow = STAR in text
            val plain = text.replaceFirst(oldValue = STAR, newValue = START)
            val base = requireNotNull(WebOrigin.parse(plain)) { "'$text' is no origin of a page" }
            val isShared = !HostNames.isName(base.host) || '.' !in base.host
            require(!isBelow || !isShared) { "'$text' allows more hosts than one organization has" }
            return OriginRule(base = base, isBelow = isBelow)
        }
    }
}
