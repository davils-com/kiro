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
 * Why a [SecretVault] did not do what it was asked.
 *
 * @since 1.0.0
 */
public enum class SecretFailure {
    /**
     * There is no secret under the name.
     *
     * @since 1.0.0
     */
    NotFound,

    /**
     * The secret has ended. It stays in the vault until it is written again or deleted.
     *
     * @since 1.0.0
     */
    Expired,

    /**
     * The secret is no text, so only [SecretVault.readBytes] reads it.
     *
     * @since 1.0.0
     */
    NotText,

    /**
     * The secret is larger than [Limits.MAX_SECRET_BYTES], or the vault is full.
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * The keychain of the system is locked, a part of it that may hold the root key is, or it still waits for an
     * answer of the user. An access after it was unlocked opens the vault.
     *
     * @since 1.0.0
     */
    Locked,

    /**
     * The user or the system refused the access to the root key, or no passphrase was entered.
     *
     * @since 1.0.0
     */
    Denied,

    /**
     * The vault needs a passphrase, and nobody can be asked for one.
     *
     * @since 1.0.0
     */
    NoPrompt,

    /**
     * The protection of the vault is weaker than [SecretsBuilder.minimumProtection] or not the one that is set, or it
     * is weaker than a keychain although the keychain of this computer is there and knows a vault of the application.
     * The last happens to a vault that was begun with [VaultMaintenance.resetWithoutKeychain] when the keychain is
     * back: [VaultMaintenance.reset] begins a new one behind the keychain.
     *
     * @since 1.0.0
     */
    Refused,

    /**
     * The root key of the vault is gone although this installation has opened the vault before, such as after the
     * keychain was reset or replaced by an empty one, or the file is older than the last change of the keys. Nothing on
     * this computer opens the file any more. A copy of the files on another computer fails like this too, and the vault
     * still opens where they came from. [VaultMaintenance.reset] begins a new one.
     *
     * @since 1.0.0
     */
    KeyLost,

    /**
     * The keychain of this computer does not know the vault, and this installation has never opened it. Its file came
     * from another computer, another user or another installation, such as with a profile that moves between computers
     * or a backup.
     *
     * Where the keychain that knows the vault still exists, the vault opens there, so nothing should be deleted before
     * that was tried. [VaultMaintenance.reset] begins a new vault on this computer.
     *
     * @since 1.0.0
     */
    KeyUnknown,

    /**
     * The file of the vault is gone although there was one, which the mark beside it, `vault.mark`, tells.
     *
     * Where the file can be restored from a backup, restore it and call [VaultMaintenance.acceptRestored];
     * [VaultMaintenance.reset] begins a new vault.
     *
     * @since 1.0.0
     */
    Vanished,

    /**
     * The file of the vault is older than the keychain or the ledger remembers, or it belongs to another vault than the
     * one that was here, such as after a backup was restored or someone put an old file back.
     * [VaultMaintenance.acceptRestored] accepts it.
     *
     * @since 1.0.0
     */
    Rollback,

    /**
     * The file of the vault was changed or is broken, or comes from a newer version of Kiro.
     *
     * @since 1.0.0
     */
    Damaged,

    /**
     * The access could not be recorded, and the audit is required.
     *
     * @since 1.0.0
     */
    AuditUnavailable,

    /**
     * The storage or the keychain does not answer.
     *
     * @since 1.0.0
     */
    Unavailable,

    /**
     * The application has stopped.
     *
     * @since 1.0.0
     */
    Closed,
}
