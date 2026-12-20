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
package com.davils.kiro.application.addon.secret.keychain

/**
 * The place of a value in a [Keychain].
 *
 * Immutable and thread-safe.
 *
 * @property service the name of the application, such as `com.acme.studio`.
 * @property account the name of the value within the application.
 * @constructor Names the place.
 * @since 1.0.0
 */
public class KeychainEntry(public val service: String, public val account: String) {
    private val facts: List<Any> get() = listOf(service, account)

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same place.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is KeychainEntry && facts == other.facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows both names.
     *
     * @return the place as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeychainEntry(service=$service, account=$account)"
}
