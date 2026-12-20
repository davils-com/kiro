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
package com.davils.kiro.application.addon.secret.keychain

import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes

/**
 * A place of the operating system for small secrets, in which a vault keeps its root key: the keychain of macOS, the
 * Credential Manager of Windows or the Secret Service of a Linux desktop.
 *
 * An implementation never throws for what the system answers and never shows a value. It may wait for the user, who is
 * asked by the system to unlock the keychain.
 *
 * @since 1.0.0
 */
public interface Keychain {
    /**
     * Reads a value.
     *
     * @param entry its place.
     * @return the value, which the caller destroys, `null` if there is none, or why it could not be read.
     * @since 1.0.0
     */
    public suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure>

    /**
     * Writes a value over the one that is there.
     *
     * @param entry its place.
     * @param secret the value, which the caller keeps.
     * @return nothing, or why it could not be written.
     * @since 1.0.0
     */
    public suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure>

    /**
     * Deletes a value. One that is not there is no failure.
     *
     * @param entry its place.
     * @return nothing, or why it could not be deleted.
     * @since 1.0.0
     */
    public suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure>
}
