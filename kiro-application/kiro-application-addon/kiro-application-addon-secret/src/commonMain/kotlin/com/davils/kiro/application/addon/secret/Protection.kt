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
 * What protects the root key of a [SecretVault], the weakest first.
 *
 * @since 1.0.0
 */
public enum class Protection {
    /**
     * A passphrase of the user, from which PBKDF2 derives the key. Only as strong as the passphrase, and an old file
     * that is put back goes unnoticed.
     *
     * @since 1.0.0
     */
    Passphrase,

    /**
     * A key of WebCrypto that never leaves the browser. A script of the page can use it as long as the page is open,
     * and an old state that is put back goes unnoticed.
     *
     * @since 1.0.0
     */
    Browser,

    /**
     * The keychain of macOS, the Credential Manager of Windows or the Secret Service of a Linux desktop.
     *
     * @since 1.0.0
     */
    Keychain,

    /**
     * A key service of the application, such as an HSM, set with [SecretsBuilder.keyService]. An old file that is put
     * back goes unnoticed, unless the application passes a ledger along with the service.
     *
     * @since 1.0.0
     */
    KeyService,
}
