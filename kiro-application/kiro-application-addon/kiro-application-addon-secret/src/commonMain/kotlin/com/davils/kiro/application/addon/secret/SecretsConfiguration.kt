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

import com.davils.kiro.application.addon.secret.audit.AuditConfiguration
import com.davils.kiro.application.addon.secret.guard.internal.KeySources
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.krypt.core.policy.CryptoPolicy
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlin.time.Duration

private const val MAX_SERVICE: Int = 128

private val printable: CharRange = '!'..'~'

/**
 * The validated configuration of the addon [Secrets].
 *
 * Immutable and thread-safe.
 *
 * @property lockAfter how long the keys stay in memory after the last access.
 * @property isOpenedAtStart whether the vault opens when the application starts.
 * @property openWithin how long the start waits for the keychain.
 * @property minimumProtection the weakest protection a vault may have.
 * @property minimumPassphrase how many characters a new passphrase has at least.
 * @property service the name of the entries in the keychain, or `null` for the one of the application.
 * @property policy the cryptography that is allowed.
 * @property audit the audit trail.
 * @param keys where the root key lies, unless it is the keychain of the system.
 * @since 1.0.0
 */
public class SecretsConfiguration internal constructor(
    public val lockAfter: Duration,
    public val isOpenedAtStart: Boolean,
    public val openWithin: Duration,
    public val minimumProtection: Protection,
    public val minimumPassphrase: Int,
    public val service: String?,
    public val policy: CryptoPolicy,
    public val audit: AuditConfiguration,
    internal val keys: KeySources,
) : Validatable {
    private val keyService: KeyManagementService? get() = keys.service

    override fun ValidationScope.validate() {
        val isTimed = lockAfter in Limits.MIN_LOCK_AFTER..Limits.MAX_LOCK_AFTER
        if (!isTimed) fail(::lockAfter, "must be from a second to a day", ViolationCodes.INVALID_LOCK_AFTER)
        val isWaiting = openWithin in Limits.MIN_OPEN_WITHIN..Limits.MAX_OPEN_WITHIN
        if (!isWaiting) {
            fail(::openWithin, "must be from a tenth of a second to a day", ViolationCodes.INVALID_OPEN_WITHIN)
        }
        val isLong = minimumPassphrase in Limits.SHORTEST_PASSPHRASE..Limits.LONGEST_PASSPHRASE
        if (!isLong) {
            val range = "${Limits.SHORTEST_PASSPHRASE} to ${Limits.LONGEST_PASSPHRASE}"
            fail(::minimumPassphrase, "must be from $range", ViolationCodes.INVALID_PASSPHRASE)
        }
        val isNamed = service?.let(::isService) ?: true
        if (!isNamed) {
            fail(::service, "must have 1 to $MAX_SERVICE printable characters", ViolationCodes.INVALID_SERVICE)
        }
        val isClear = keys.keychain == null || keyService == null
        if (!isClear) fail(::keyService, "excludes a keychain", ViolationCodes.AMBIGUOUS_PROTECTION)
    }

    private fun isService(name: String): Boolean =
        name.length in 1..MAX_SERVICE && name.all { character -> character in printable }

    /**
     * Shows the settings, without the keychain and the key service.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "SecretsConfiguration(lockAfter=$lockAfter, minimumProtection=$minimumProtection, audit=$audit)"
}
