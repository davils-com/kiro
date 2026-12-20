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
 * The name of a secret in a [SecretVault], such as `database/password`.
 *
 * A name has 1 to [MAX_LENGTH] characters: ASCII letters and digits, and `.`, `_`, `-` and `/` between them. It is no
 * secret itself: the audit trail shows it, so it never holds one.
 *
 * @property value the name as text.
 * @constructor Checks [value].
 * @throws IllegalArgumentException if [value] breaks the rule.
 * @since 1.0.0
 */
public class SecretName(public val value: String) : Comparable<SecretName> {
    init {
        require(isValid(value)) { "A name of a secret has letters, digits and single separators between them" }
    }

    /**
     * Orders names by their text.
     *
     * @param other the other name.
     * @return a negative number, zero or a positive number.
     * @since 1.0.0
     */
    override fun compareTo(other: SecretName): Int = value.compareTo(other.value)

    /**
     * Compares the text.
     *
     * @param other the other value.
     * @return whether [other] is the same name.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is SecretName && value == other.value

    /**
     * Hashes the text.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = value.hashCode()

    /**
     * Shows the name.
     *
     * @return the name as text.
     * @since 1.0.0
     */
    override fun toString(): String = value

    /**
     * Reads names.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * How many characters a name has at most.
         *
         * @since 1.0.0
         */
        public const val MAX_LENGTH: Int = 256

        private val rule: Regex = Regex("[A-Za-z0-9]+(?:[._/-][A-Za-z0-9]+)*")

        /**
         * Reads a name that comes from outside, such as from a configuration.
         *
         * @param text the text.
         * @return the name, or `null` if [text] breaks the rule.
         * @since 1.0.0
         */
        public fun parseOrNull(text: String): SecretName? = text.takeIf(::isValid)?.let(::SecretName)

        private fun isValid(text: String): Boolean = text.length <= MAX_LENGTH && rule.matches(text)
    }
}
