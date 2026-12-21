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

package com.davils.kiro.application.addon.instance

/**
 * What the addon [Instance] decided when it started: the role of this instance and the effective settings, after the
 * policy of an administrator was applied.
 *
 * Immutable and safe to share between threads.
 *
 * @property role the role of this instance.
 * @property mode the effective mode.
 * @property handoff what this instance does with its windows when a later start hands over.
 * @property schemes the schemes of links this instance takes, the schemes of the application that the policy allows.
 * @property isForwarding whether this instance takes what later starts hand over; `false` when it is no primary, the
 *   policy disabled forwarding or its local server could not be opened.
 * @since 1.0.0
 */
public class InstanceState internal constructor(
    public val role: InstanceRole,
    public val mode: InstanceMode,
    public val handoff: Handoff,
    public val schemes: Set<String>,
    public val isForwarding: Boolean,
) {
    private val facts: List<Any> get() = listOf(role, mode, handoff, schemes, isForwarding)

    /**
     * Whether [link] has one of [schemes], compared without regard to case.
     *
     * @param link the link, such as `myapp://servers/3`.
     * @return whether this instance takes links of its scheme.
     * @since 1.0.0
     */
    public fun isAllowed(link: String): Boolean {
        val scheme = link.substringBefore(delimiter = ':', missingDelimiterValue = "")
        return scheme.isNotEmpty() && scheme.lowercase() in schemes
    }

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same state.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is InstanceState && other.facts == facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows the role, the mode, the handoff, the number of schemes and whether it forwards.
     *
     * @return the state as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "InstanceState(role=$role, mode=$mode, handoff=$handoff, schemes=${schemes.size}, forwarding=$isForwarding)"
}
