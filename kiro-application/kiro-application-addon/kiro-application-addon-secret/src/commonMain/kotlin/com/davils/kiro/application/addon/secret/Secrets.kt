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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.secret.guard.internal.platformKeys
import com.davils.kiro.application.addon.secret.internal.SecretSession
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.secret"

/**
 * The secrets of an application, configured by [SecretsBuilder] and installed next to `FileSystem` with
 * `install(Secrets)`; its id is `com.davils.kiro.secret`. Its instance is the [SecretVault].
 *
 * The secrets lie encrypted in one file, `data://secrets/vault.krypt`; on Windows a vault behind the keychain lies in
 * `state://secrets/vault.krypt`, because its key does not move with the profile. Its root key lies in the keychain of
 * macOS, in the Credential Manager of Windows or in the Secret Service of a Linux desktop, which remembers the last
 * state of the file as well, so that an old one is refused. A mark beside the file, `vault.mark`, tells that there was
 * a vault, so that a deleted one is missed.
 *
 * - **Without a keychain** a new vault asks for a passphrase, through the prompt another addon brings, such as
 *   `Desktop`, or through the console. In a browser a key of WebCrypto that cannot be read protects it. Both are
 *   weaker, which the log, the health and [SecretVault.protection] tell, and [SecretsBuilder.minimumProtection]
 *   forbids them. A vault never changes to a weaker protection by itself: a keychain that is locked or refuses is a
 *   failure.
 * - **Lock.** The keys leave the memory after [SecretsBuilder.lockAfter] without an access.
 * - **Audit.** Every access is recorded, never with a value.
 * - **Configurations** refer to a secret with `${secret:database/password}` once `secretVault()` stands in the
 *   block of `Config`.
 *
 * A keychain that waits for the user holds the start up for [SecretsBuilder.openWithin] at most, and the vault opens
 * once it answers. A vault that cannot be opened does not keep the application from its start: [SecretVault.state]
 * tells why, the health is down, and every access answers with the failure, so that the application can offer
 * [VaultMaintenance.acceptRestored] or [VaultMaintenance.reset]. A configuration that refers to a secret refuses the
 * start then.
 *
 * **There is no way back without the root key.** When the keychain is lost, such as after the password of the user
 * was reset by an administrator, the secrets are lost and have to be entered again.
 *
 * @since 1.0.0
 */
public val Secrets: Addon<SecretsBuilder, SecretsConfiguration, SecretVault> =
    createAddon(id = ID, configuration = ::SecretsBuilder) {
        val settings = configuration
        val files = requires(FileSystem)
        val running = MutableStateFlow<SecretSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val keys = platformKeys(service = settings.service ?: "kiro.${host.name}")
            val session = SecretSession.of(context = this, files = files.get(), configuration = settings, keys = keys)
            running.value = session
            session.begin()
        }
        stop { _ ->
            val session = running.value
            running.value = null
            session?.close()
        }
    }
