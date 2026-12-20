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
package com.davils.kiro.application.core.passphrase

/**
 * What a [PassphrasePrompt] is asked.
 *
 * Immutable and thread-safe.
 *
 * @property purpose why the passphrase is needed.
 * @property minimumLength how many characters a new passphrase has at least.
 * @property attempt how often the passphrase was asked for, starting at 1; above 1 the one before was refused.
 * @constructor Describes the question.
 * @throws IllegalArgumentException if [minimumLength] or [attempt] is below 1.
 * @since 1.0.0
 */
public class PassphraseRequest(
    public val purpose: PassphrasePurpose,
    public val minimumLength: Int = 1,
    public val attempt: Int = 1,
) {
    init {
        require(minimumLength >= 1) { "A passphrase has at least one character" }
        require(attempt >= 1) { "The attempts are counted from 1" }
    }

    private val facts: List<Any> get() = listOf(purpose, minimumLength, attempt)

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] asks the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is PassphraseRequest && facts == other.facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows the values.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "PassphraseRequest(purpose=$purpose, minimumLength=$minimumLength, attempt=$attempt)"
}
