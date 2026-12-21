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
package com.davils.kiro.application.addon.secret.audit

/**
 * What the check of the local audit trail of a vault found.
 *
 * The check proves that no entry between two seals was changed, removed or put in. It cannot prove that entries after
 * the last seal are complete, nor that someone with the rights of the user did not cut the end off; only a sink that
 * hands the entries on to another machine does.
 *
 * Immutable and thread-safe.
 *
 * @property entries how many entries the current file has.
 * @property seals how many of them are seals that fit.
 * @property brokenAt the number of the first line that does not fit, starting at 1, or `null` if all do.
 * @since 1.0.0
 */
public class AuditReport internal constructor(
    public val entries: Int,
    public val seals: Int,
    public val brokenAt: Int?,
) {
    /**
     * Whether every line fits.
     *
     * @since 1.0.0
     */
    public val isIntact: Boolean get() = brokenAt == null

    private val facts: List<Any?> get() = listOf(entries, seals, brokenAt)

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same report.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is AuditReport && facts == other.facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows the numbers.
     *
     * @return the report as text.
     * @since 1.0.0
     */
    override fun toString(): String = "AuditReport(entries=$entries, seals=$seals, brokenAt=${brokenAt ?: "none"})"
}
