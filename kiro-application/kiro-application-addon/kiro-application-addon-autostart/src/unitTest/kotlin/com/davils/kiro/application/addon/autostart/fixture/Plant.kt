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

package com.davils.kiro.application.addon.autostart.fixture

import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.createAddon
import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.provider.ProviderResult
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.autostart.Autostart
import com.davils.kiro.application.addon.autostart.AutostartBuilder
import com.davils.kiro.application.addon.autostart.AutostartControl
import com.davils.kiro.application.addon.autostart.AutostartEvent
import com.davils.kiro.application.addon.autostart.config.autostart
import com.davils.kiro.application.addon.autostart.internal.AutostartOverlay
import com.davils.kiro.application.addon.autostart.internal.AutostartOverlays
import com.davils.kiro.application.addon.autostart.internal.AutostartPlatform
import com.davils.kiro.application.addon.autostart.internal.LinuxPlatform
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.knot.environment.environment
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.io.bytestring.decodeToString

internal const val LAUNCHER: String = "/opt/plant/bin/plant"

internal const val ENTRY: String = "autostart://plant.desktop"

internal const val USER: String = "config://autostart.yaml"

internal const val POLICY: String = "policy://autostart.yaml"

internal class Plant(
    val inspection: FakeInspection = FakeInspection(),
    platform: AutostartPlatform? = null,
    private val overlay: AutostartOverlay? = null,
) {
    private val providers: Map<String, BrokenProvider> = SCHEMES.associateWith { _ -> BrokenProvider() }
    private val published: MutableStateFlow<List<AutostartEvent>> = MutableStateFlow(emptyList())

    val platform: AutostartPlatform = platform ?: LinuxPlatform(environment = { _ -> null }, inspection = inspection)

    val autostart: BrokenProvider = BrokenProvider()

    val logging: RecordingLogging = RecordingLogging()

    val events: List<AutostartEvent> get() = published.value

    suspend fun write(scope: CoroutineScope, path: String, text: String) {
        val files = fileSystem(scope) { mounted(hasAutostart = true, isWritable = true) }
        val _ = files.writeText(Path.parse(path), text).getOrThrow()
        files.close()
    }

    suspend fun read(path: String): String? {
        val parsed = Path.parse(path)
        val provider = providers[parsed.scheme.toString()] ?: autostart
        val chunks = provider.read(path = parsed.outer, offset = 0, length = null, chunkSize = CHUNK).toList()
        val bytes = chunks.map { chunk -> (chunk as? ProviderResult.Success)?.value }
        return bytes.takeIf { found -> null !in found }?.joinToString(separator = "") { chunk ->
            chunk?.decodeToString().orEmpty()
        }
    }

    fun application(
        scope: CoroutineScope,
        isConfigured: Boolean = true,
        hasAutostart: Boolean = true,
        describe: AutostartBuilder.() -> Unit = {},
    ): Application {
        val recording = createAddon(id = "com.acme.recording") {
            extend(ApplicationLoggings, logging)
            overlay?.let { told -> extend(AutostartOverlays, told) }
            subscribe(AutostartEvent.TOPIC) { envelope -> published.update { current -> current + envelope.payload } }
            start { logging }
        }
        val fake = platform
        return kiro(scope) {
            identity {
                name = "plant"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            kaddon {
                install(recording)
                install(FileSystem) {
                    isStorageMounted = false
                    katalog { mounted(hasAutostart = hasAutostart, isWritable = false) }
                }
                if (isConfigured && overlay == null) {
                    install(Config) {
                        environment = environment { layer(emptyMap()) }
                        autostart()
                    }
                }
                install(Autostart) {
                    platform = fake
                    launcher = LAUNCHER
                    describe()
                }
            }
        }
    }

    suspend fun started(
        scope: CoroutineScope,
        hasAutostart: Boolean = true,
        describe: AutostartBuilder.() -> Unit = {},
    ): Application {
        val application = application(scope = scope, hasAutostart = hasAutostart, describe = describe)
        application.start().failureOrNull() shouldBe null
        return application
    }

    suspend fun refused(
        scope: CoroutineScope,
        isConfigured: Boolean = true,
        describe: AutostartBuilder.() -> Unit = {},
    ): StartFailure? {
        val application = application(scope = scope, isConfigured = isConfigured, describe = describe)
        val failure = application.start().failureOrNull()
        val _ = application.stop()
        return failure
    }

    suspend fun awaitEvent(predicate: (AutostartEvent) -> Boolean): AutostartEvent {
        eventually { events.any(predicate) }
        return events.first(predicate)
    }

    private fun FileSystemBuilder.mounted(hasAutostart: Boolean, isWritable: Boolean) {
        providers.forEach { [scheme, provider] ->
            mount(Scheme.of(scheme)) {
                this.provider = provider
                isReadOnly = !isWritable && scheme in SHARED
                isWatched = !isWritable
            }
        }
        if (hasAutostart) {
            mount(Scheme.of("autostart")) {
                provider = autostart
                isWatched = !isWritable
            }
        }
    }

    private companion object {
        const val CHUNK: Int = 65_536

        val SCHEMES: List<String> = listOf("config", "state", "system", "policy")

        val SHARED: Set<String> = setOf("system", "policy")
    }
}

internal val Application.control: AutostartControl get() = checkNotNull(host.addons.find(Autostart))
