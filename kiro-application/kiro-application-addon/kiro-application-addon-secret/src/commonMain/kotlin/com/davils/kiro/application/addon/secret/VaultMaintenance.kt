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

import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.kore.core.outcome.Outcome

/**
 * What an administrator does with a [SecretVault]. Every call is recorded in the audit trail, and every failure is a
 * value.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface VaultMaintenance {
    /**
     * Replaces the root key and the keys of the secrets and encrypts every secret again. Behind a passphrase the
     * passphrase and its key stay; [changePassphrase] replaces them.
     *
     * @return nothing, or why it could not be done; the old keys work on then.
     * @since 1.0.0
     */
    public suspend fun rotate(): Outcome<Unit, SecretFailure>

    /**
     * Asks for the passphrase and for a new one. Only a vault behind [Protection.Passphrase] has one.
     *
     * @return nothing, or why it was not changed; [SecretFailure.Refused] if the vault has no passphrase.
     * @since 1.0.0
     */
    public suspend fun changePassphrase(): Outcome<Unit, SecretFailure>

    /**
     * Opens a vault that was refused with [SecretFailure.Rollback], because its file was restored from a backup on
     * purpose. Everything that was changed after the backup is gone.
     *
     * @return nothing, or why it could not be opened.
     * @since 1.0.0
     */
    public suspend fun acceptRestored(): Outcome<Unit, SecretFailure>

    /**
     * Deletes the vault with every secret and its keys, and begins an empty one. Nothing brings the secrets back.
     *
     * @return nothing, or why it could not be done.
     * @since 1.0.0
     */
    public suspend fun reset(): Outcome<Unit, SecretFailure>

    /**
     * Checks that no one changed the local audit trail.
     *
     * @return what was found, or why it could not be checked.
     * @since 1.0.0
     */
    public suspend fun verifyAudit(): Outcome<AuditReport, SecretFailure>
}
