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
package com.davils.kiro.application.addon.secret

import kotlin.time.Instant

/**
 * What a [SecretVault] tells about a secret without its value.
 *
 * Immutable and thread-safe.
 *
 * @property name the name.
 * @property version how often the secret was written, starting at 1.
 * @property createdAt when it was written first.
 * @property changedAt when it was written last.
 * @property expiresAt when it ends, or `null` for never.
 * @since 1.0.0
 */
public class SecretDescription internal constructor(
    public val name: SecretName,
    public val version: Long,
    public val createdAt: Instant,
    public val changedAt: Instant,
    public val expiresAt: Instant?,
) {
    private val facts: List<Any?> get() = listOf(name, version, createdAt, changedAt, expiresAt)

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same description.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is SecretDescription && facts == other.facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows the name, the version and the end.
     *
     * @return the description as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "SecretDescription(name=$name, version=$version, expiresAt=${expiresAt ?: "never"})"
}
