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
package com.davils.kiro.application.addon.secret.fixture

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.write
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.Secrets
import com.davils.kiro.application.addon.secret.SecretsBuilder
import com.davils.kiro.application.addon.secret.SecretsConfiguration
import com.davils.kiro.application.addon.secret.guard.internal.PlatformKeys
import com.davils.kiro.application.addon.secret.guard.internal.platformKeys
import com.davils.kiro.application.addon.secret.internal.SecretSession
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.core.passphrase.ApplicationPassphrases
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString

internal const val VAULT_PATH: String = "data://secrets/vault.krypt"

internal const val MARK_PATH: String = "data://secrets/vault.mark"

internal const val AUDIT_PATH: String = "logs://secrets/audit.log"

private fun providersOf(power: Power): Map<String, KeptProvider> =
    listOf("config", "state", "data", "logs").associateWith { _ -> KeptProvider(power) }

private fun secretsOf(keys: PlatformKeys): Addon<SecretsBuilder, SecretsConfiguration, SecretVault> =
    createAddon(id = "com.davils.kiro.secret", configuration = ::SecretsBuilder) {
        val settings = configuration
        val files = requires(FileSystem)
        val running = MutableStateFlow<SecretSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = SecretSession.of(context = this, files = files.get(), configuration = settings, keys = keys)
            running.value = session
            session.begin()
        }
        stop { _ -> running.value?.close() }
    }

internal class Studio(
    val keychain: MemoryKeychain = MemoryKeychain(),
    private val prompt: PassphrasePrompt? = null,
    private val name: String = "studio",
    private val power: Power = Power(),
    private val providers: Map<String, KeptProvider> = providersOf(power),
    isRoaming: Boolean = false,
) {
    private val secrets: Addon<SecretsBuilder, SecretsConfiguration, SecretVault> =
        Secrets.takeIf { platformKeys(name).isRoaming == isRoaming } ?: secretsOf(PlatformKeys(isRoaming = isRoaming))

    val logging: RecordingLogging = RecordingLogging()

    fun breakDisk(isBroken: Boolean, scheme: String = "data") {
        providers.getValue(scheme).isBroken = isBroken
    }

    fun fillDisk(isFull: Boolean, scheme: String) {
        providers.getValue(scheme).isFull = isFull
    }

    fun onLock(scheme: String, block: () -> Unit) {
        providers.getValue(scheme).onLock = block
    }

    fun renamed(name: String): Studio =
        Studio(keychain = keychain, prompt = prompt, name = name, power = power, providers = providers)

    fun roaming(): Studio = Studio(
        keychain = keychain,
        prompt = prompt,
        name = name,
        power = power,
        providers = providers,
        isRoaming = true,
    )

    suspend fun read(scope: CoroutineScope, path: String): ByteString? {
        val files = fileSystem(scope) { mounted() }
        val bytes = files.readBytes(Path.parse(path)).getOrNull()
        files.close()
        return bytes
    }

    suspend fun file(scope: CoroutineScope): ByteString = checkNotNull(read(scope, VAULT_PATH)) { "There is no vault" }

    suspend fun textOf(scope: CoroutineScope, path: String): String {
        val bytes = checkNotNull(read(scope, path)) { "There is no $path" }
        return bytes.decodeToString()
    }

    suspend fun write(scope: CoroutineScope, path: String, bytes: ByteString) {
        val files = fileSystem(scope) { mounted() }
        val _ = files.write(Path.parse(path), bytes).getOrThrow()
        files.close()
    }

    suspend fun delete(scope: CoroutineScope, path: String) {
        val files = fileSystem(scope) { mounted() }
        files.delete(Path.parse(path)).getOrThrow()
        files.close()
    }

    suspend fun names(scope: CoroutineScope, path: String): List<String> {
        val files = fileSystem(scope) { mounted() }
        val entries = files.list(Path.parse(path)).getOrThrow()
        files.close()
        return entries.mapNotNull { entry -> entry.path.name }
    }

    fun application(
        scope: CoroutineScope,
        more: HostBuilder.() -> Unit = {},
        describe: SecretsBuilder.() -> Unit = {},
    ): Application {
        val recording = createAddon(id = "com.acme.logging") {
            extend(ApplicationLoggings, logging)
            prompt?.let { found -> extend(ApplicationPassphrases, found) }
            start { logging }
        }
        return kiro(scope) {
            identity {
                name = this@Studio.name
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            kaddon {
                install(recording)
                install(FileSystem) {
                    isStorageMounted = false
                    katalog { mounted() }
                }
                install(secrets) {
                    keychain = this@Studio.keychain
                    describe()
                }
                more()
            }
        }
    }

    suspend fun started(
        scope: CoroutineScope,
        more: HostBuilder.() -> Unit = {},
        describe: SecretsBuilder.() -> Unit = {},
    ): Application {
        val application = application(scope, more, describe)
        application.start().failureOrNull() shouldBe null
        return application
    }

    suspend fun <T> opened(
        scope: CoroutineScope,
        describe: SecretsBuilder.() -> Unit = {},
        test: suspend (SecretVault) -> T,
    ): T {
        val application = started(scope, describe = describe)
        val result = test(application.vault)
        application.stop().isClean shouldBe true
        return result
    }

    private fun FileSystemBuilder.mounted() {
        providers.forEach { [scheme, provider] -> mount(Scheme.of(scheme)) { this.provider = provider } }
    }
}

internal val Application.vault: SecretVault
    get() = checkNotNull(host.addons.find(Secrets.id, SecretVault::class))
