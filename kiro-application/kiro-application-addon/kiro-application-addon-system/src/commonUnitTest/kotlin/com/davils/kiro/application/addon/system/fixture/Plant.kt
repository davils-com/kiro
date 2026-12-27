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

package com.davils.kiro.application.addon.system.fixture

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.createAddon
import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.system.System
import com.davils.kiro.application.addon.system.SystemAudit
import com.davils.kiro.application.addon.system.SystemBuilder
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.knot.environment.environment
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import com.davils.kron.testing.VirtualClock
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

internal class Plant(
    val platform: FakePlatform = FakePlatform(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val providers: Map<String, KeptProvider> = SCHEMES.associateWith { _ -> KeptProvider() }
    private val published: MutableStateFlow<List<SystemEvent>> = MutableStateFlow(emptyList())
    private val audited: MutableStateFlow<List<SystemAudit>> = MutableStateFlow(emptyList())

    val clock: VirtualClock = VirtualClock(TimeSource.Monotonic)

    val logging: RecordingLogging = RecordingLogging()

    val events: List<SystemEvent> get() = published.value

    val audits: List<SystemAudit> get() = audited.value

    suspend fun write(scope: CoroutineScope, path: String, text: String) {
        val files = fileSystem(scope) { mounted(isWritable = true) }
        val target = Path.parse(path)
        target.parent?.let { directory -> val _ = files.createDirectory(directory) }
        val _ = files.writeText(target, text).getOrThrow()
        files.close()
    }

    fun application(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        more: HostBuilder.() -> Unit = {},
        describe: SystemBuilder.() -> Unit = {},
    ): Application {
        val recording = createAddon(id = "com.acme.recording") {
            extend(ApplicationLoggings, logging)
            subscribe(SystemEvent.TOPIC) { envelope -> published.update { current -> current + envelope.payload } }
            subscribe(SystemAudit.TOPIC) { envelope -> audited.update { current -> current + envelope.payload } }
            start { logging }
        }
        val fake = platform
        return kiro(scope = scope, dispatcher = dispatcher) {
            identity {
                name = "plant"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            telemetry {
                clock = this@Plant.clock
                timeSource = TimeSource.Monotonic
            }
            kaddon {
                install(recording)
                config?.let { block ->
                    install(FileSystem) {
                        isStorageMounted = false
                        katalog { mounted(isWritable = false) }
                    }
                    install(Config) {
                        environment = environment { layer(emptyMap()) }
                        block()
                    }
                }
                install(System) {
                    platform = fake
                    dedupeWindow = SHORT
                    detectorInterval = DETECTOR
                    describe()
                }
                more()
            }
        }
    }

    suspend fun started(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        more: HostBuilder.() -> Unit = {},
        describe: SystemBuilder.() -> Unit = {},
    ): Application {
        val application = application(scope = scope, config = config, more = more, describe = describe)
        application.start().failureOrNull() shouldBe null
        return application
    }

    suspend fun refused(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        describe: SystemBuilder.() -> Unit = {},
    ): StartFailure? {
        val application = application(scope = scope, config = config, describe = describe)
        val failure = application.start().failureOrNull()
        val _ = application.stop()
        return failure
    }

    suspend fun awaitEvent(predicate: (SystemEvent) -> Boolean): SystemEvent {
        eventually { events.any(predicate) }
        return events.first(predicate)
    }

    suspend fun awaitAudit(predicate: (SystemAudit) -> Boolean): SystemAudit {
        eventually { audits.any(predicate) }
        return audits.first(predicate)
    }

    private fun FileSystemBuilder.mounted(isWritable: Boolean) {
        providers.forEach { [scheme, provider] ->
            mount(Scheme.of(scheme)) {
                this.provider = provider
                isReadOnly = !isWritable && scheme in SHARED
            }
        }
    }

    private companion object {
        val SCHEMES: List<String> = listOf("config", "state", "system", "policy")

        val SHARED: Set<String> = setOf("system", "policy")

        val DETECTOR: Duration = 100.milliseconds
    }
}

internal val Application.system: SystemSession get() = checkNotNull(host.addons.find(System))
