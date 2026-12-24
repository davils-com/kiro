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

package com.davils.kiro.platform.web.policy

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * The origins a [WebPolicy] allows for one purpose.
 *
 * @property isAnySecure whether every origin is allowed that nobody in between can change.
 * @since 1.0.0
 */
public class OriginRules internal constructor(rules: List<OriginRule>, public val isAnySecure: Boolean) {
    /**
     * The origins that are allowed by name.
     *
     * @since 1.0.0
     */
    public val rules: List<OriginRule> = rules.distinct().immutableList()

    /**
     * Whether nothing is allowed.
     *
     * @since 1.0.0
     */
    public val isEmpty: Boolean get() = rules.isEmpty() && !isAnySecure

    /**
     * Checks an origin.
     *
     * @param origin the origin.
     * @return whether it is allowed.
     * @since 1.0.0
     */
    public fun covers(origin: WebOrigin): Boolean {
        val isSecure = isAnySecure && origin.scheme == "https"
        return isSecure || rules.any { rule -> rule.covers(origin) }
    }

    override fun equals(other: Any?): Boolean =
        other is OriginRules && rules == other.rules && isAnySecure == other.isAnySecure

    override fun hashCode(): Int = listOf(rules, isAnySecure).hashCode()

    override fun toString(): String = "OriginRules(rules=$rules, isAnySecure=$isAnySecure)"
}
