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
 * The check reads the current file and every archive of the vault, `audit-<time>.log`, in their order. The vault keeps
 * its last seal in its own encrypted file, so the check proves that no entry before that seal was changed, removed or
 * put in, also when every seal behind the change was removed. It cannot prove that entries after it are complete; only
 * a sink that hands the entries on to another machine does. In a trail that an earlier version began, this holds from
 * the first lock of the vault with this one on.
 *
 * Immutable and thread-safe.
 *
 * @property entries how many entries the trail of the vault has, in all its files.
 * @property seals how many of them are seals that fit.
 * @property brokenAt the number of the first line that does not fit in the file [brokenIn], starting at 1, or `null` if
 * all do.
 * @property brokenIn the name of the file with that line, or of the one that is missing or has lost the last seal the
 * vault remembers, or `null` if the trail is whole.
 * @since 1.0.0
 */
public class AuditReport internal constructor(
    public val entries: Int,
    public val seals: Int,
    public val brokenAt: Int?,
    public val brokenIn: String? = null,
) {
    /**
     * Whether every line fits and nothing is missing.
     *
     * @since 1.0.0
     */
    public val isIntact: Boolean get() = brokenAt == null && brokenIn == null

    private val facts: List<Any?> get() = listOf(entries, seals, brokenAt, brokenIn)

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
    override fun toString(): String {
        val place = brokenIn?.let { name -> ", brokenIn=$name" }.orEmpty()
        return "AuditReport(entries=$entries, seals=$seals, brokenAt=${brokenAt ?: "none"}$place)"
    }
}
