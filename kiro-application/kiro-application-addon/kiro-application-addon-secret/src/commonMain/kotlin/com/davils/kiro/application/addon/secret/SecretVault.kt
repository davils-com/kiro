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

import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant

/**
 * The secrets of an application, such as passwords, tokens and keys, encrypted in its storage.
 *
 * A value is lent to a block and destroyed afterwards. On the JVM and in a browser this is the best that can be done:
 * the garbage collector and the platform make copies that nobody can overwrite.
 *
 * Every access opens the vault when it is locked, which may ask the user for a passphrase or to unlock the keychain,
 * and is recorded in the audit trail. Every failure is a value; nothing is thrown but the cancellation of the caller
 * and what a block throws.
 *
 * Thread-safe. Several processes of an application may use the same vault; a write waits for the other.
 *
 * @since 1.0.0
 */
public interface SecretVault {
    /**
     * Whether the vault can be used.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<VaultState>

    /**
     * What protects the root key, or `null` until the vault was opened once.
     *
     * @since 1.0.0
     */
    public val protection: Protection?

    /**
     * What an administrator does with the vault, such as replacing its keys.
     *
     * @since 1.0.0
     */
    public val maintenance: VaultMaintenance

    /**
     * Writes bytes over the ones that are there.
     *
     * @param name their name.
     * @param secret the bytes, which the caller keeps and destroys.
     * @param expiresAt when they end, or `null` for never.
     * @return what was written, or why it was not.
     * @since 1.0.0
     */
    public suspend fun write(
        name: SecretName,
        secret: SecretBytes,
        expiresAt: Instant? = null,
    ): Outcome<SecretDescription, SecretFailure>

    /**
     * Lends bytes to [block] and destroys them afterwards.
     *
     * @param R the result of [block].
     * @param name their name.
     * @param block uses the bytes and does not keep them. It may use the vault.
     * @return what [block] returns, or why the bytes could not be read.
     * @since 1.0.0
     */
    public suspend fun <R> readBytes(name: SecretName, block: suspend (SecretBytes) -> R): Outcome<R, SecretFailure>

    /**
     * Deletes a secret.
     *
     * @param name its name.
     * @return whether there was one, or why it could not be deleted.
     * @since 1.0.0
     */
    public suspend fun delete(name: SecretName): Outcome<Boolean, SecretFailure>

    /**
     * Describes every secret, without its value.
     *
     * @return the descriptions by name, or why they could not be read.
     * @since 1.0.0
     */
    public suspend fun list(): Outcome<List<SecretDescription>, SecretFailure>

    /**
     * Opens the vault, when it is not open.
     *
     * @return nothing, or why it could not be opened.
     * @since 1.0.0
     */
    public suspend fun unlock(): Outcome<Unit, SecretFailure>

    /**
     * Overwrites the keys in memory. The next access opens the vault again.
     *
     * @since 1.0.0
     */
    public suspend fun lock()
}
