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

/**
 * Whether a [SecretVault] can be used.
 *
 * @since 1.0.0
 */
public sealed interface VaultState {
    /**
     * The keys are in memory.
     *
     * @since 1.0.0
     */
    public object Open : VaultState {
        override fun toString(): String = "Open"
    }

    /**
     * The keys are not in memory. The next access opens the vault, which may ask for a passphrase.
     *
     * @since 1.0.0
     */
    public object Locked : VaultState {
        override fun toString(): String = "Locked"
    }

    /**
     * The vault could not be opened the last time. Every access tries again.
     *
     * @property failure why.
     * @since 1.0.0
     */
    public class Unusable internal constructor(public val failure: SecretFailure) : VaultState {
        /**
         * Compares the failure.
         *
         * @param other the other value.
         * @return whether [other] has the same failure.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Unusable && failure == other.failure

        /**
         * Hashes the failure.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = failure.hashCode()

        /**
         * Shows the failure.
         *
         * @return the state as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Unusable($failure)"
    }
}
