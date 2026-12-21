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

import com.davils.kiro.application.addon.secret.audit.AuditBuilder
import com.davils.kiro.application.addon.secret.audit.AuditConfiguration
import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.krypt.core.policy.CryptoPolicy
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlin.time.Duration

/**
 * Describes the vault of the addon [Secrets]; every value has a default.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class SecretsBuilder internal constructor() : ValidatingBuilder<SecretsConfiguration>() {
    private var keyService: KeyManagementService? = null
    private var audit: AuditConfiguration? = null

    override val subject: String get() = "secrets"

    /**
     * How long the keys stay in memory after the last access; 15 minutes by default, from a second to a day.
     *
     * @since 1.0.0
     */
    public var lockAfter: Duration = Limits.DEFAULT_LOCK_AFTER
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the vault opens when the application starts; `true` by default, which references of configurations need.
     * With `false` the first access opens it.
     *
     * An application that may ask for a passphrase at its start gives its addons longer than the 30 seconds they have
     * by default, with `timeouts { start = 5.minutes }` in its block `kaddon`.
     *
     * @since 1.0.0
     */
    public var isOpenedAtStart: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The weakest protection a vault may have; [Protection.Passphrase] by default. With [Protection.Keychain] a
     * computer without a keychain and every browser are refused.
     *
     * @since 1.0.0
     */
    public var minimumProtection: Protection = Protection.Passphrase
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How many characters a new passphrase has at least; 12 by default and at least.
     *
     * @since 1.0.0
     */
    public var minimumPassphrase: Int = Limits.SHORTEST_PASSPHRASE
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The name of the entries in the keychain, such as `com.acme.studio`; `kiro.` and the name of the application by
     * default. It stays the same for the life of the application, because a vault is not found under another one.
     *
     * @since 1.0.0
     */
    public var service: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The keychain to use instead of the one of the system, such as the one of `kiro-application-testing` in a test.
     *
     * @since 1.0.0
     */
    public var keychain: Keychain? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The cryptography that is allowed; [CryptoPolicy.Modern] by default.
     *
     * @since 1.0.0
     */
    public var policy: CryptoPolicy = CryptoPolicy.Modern
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Protects the vault with a key service of the application instead of the keychain, such as an HSM or a service in
     * the network. A server without a user needs one, because nobody enters a passphrase there.
     *
     * @param service the service, which must refuse a ciphertext that was changed.
     * @since 1.0.0
     */
    public fun keyService(service: KeyManagementService) {
        checkOpen()
        keyService = service
    }

    /**
     * Describes the audit trail, which is always written.
     *
     * @param block describes it.
     * @since 1.0.0
     */
    public fun audit(block: AuditBuilder.() -> Unit) {
        val described = nested(builder = AuditBuilder(), property = SecretsConfiguration::audit, block = block)
        audit = described ?: audit
    }

    override fun assemble(): SecretsConfiguration = SecretsConfiguration(
        lockAfter = lockAfter,
        isOpenedAtStart = isOpenedAtStart,
        minimumProtection = minimumProtection,
        minimumPassphrase = minimumPassphrase,
        service = service,
        policy = policy,
        audit = audit ?: AuditBuilder().build(),
        keychain = keychain,
        keyService = keyService,
    )
}
