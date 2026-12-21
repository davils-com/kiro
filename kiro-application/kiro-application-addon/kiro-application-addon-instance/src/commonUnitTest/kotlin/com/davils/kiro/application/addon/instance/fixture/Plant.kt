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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kaddon.core.addon.createAddon
import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.instance.Instance
import com.davils.kiro.application.addon.instance.InstanceBuilder
import com.davils.kiro.application.addon.instance.InstanceEvent
import com.davils.kiro.application.addon.instance.InstanceState
import com.davils.kiro.application.addon.instance.config.instance
import com.davils.kiro.application.addon.instance.internal.Election
import com.davils.kiro.application.addon.instance.internal.Identity
import com.davils.kiro.application.addon.instance.internal.InstancePlatform
import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.LockElection
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.activation.ApplicationActivations
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.knot.environment.environment
import com.davils.knot.testing.RecordingFailureSink
import com.davils.kore.core.version.SemanticVersion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.seconds
import com.davils.katalog.core.FileSystem as Files

internal class Plant {
    private val providers: Map<String, KeptProvider> = SCHEMES.associateWith { _ -> KeptProvider() }
    private val allowed: MutableStateFlow<List<Long>> = MutableStateFlow(emptyList())

    val logging: RecordingLogging = RecordingLogging()

    val failures: RecordingFailureSink = RecordingFailureSink()

    val courier: MemoryCourier = MemoryCourier()

    val state: KeptProvider get() = providers.getValue("state")

    val foregrounds: List<Long> get() = allowed.value

    var activation: String? = null

    var election: ((Files) -> Election)? = null

    var isConcluding: Boolean = true

    var isConnected: Boolean = true

    var isDescribed: Boolean = true

    var hasHandler: Boolean = true

    var custom: InstancePlatform? = null

    val platform: InstancePlatform get() = custom ?: InstancePlatform(
        election = { files, _ -> election?.invoke(files) ?: LockElection(files) },
        courier = courier,
        foreground = { processId -> allowed.update { current -> current + processId } },
        token = { activation },
        links = { emptyList() },
        processId = MemoryListener.CLIENT,
        isConcluding = isConcluding,
    )

    suspend fun write(scope: CoroutineScope, path: String, text: String) {
        val files = fileSystem(scope) { mounted(isWritable = true) }
        val target = Path.parse(path)
        target.parent?.let { directory -> val _ = files.createDirectory(directory) }
        val _ = files.writeText(target, text).getOrThrow()
        files.close()
    }

    suspend fun read(scope: CoroutineScope, path: String): String? {
        val files = fileSystem(scope) { mounted(isWritable = true) }
        val text = files.readText(Path.parse(path)).getOrNull()
        files.close()
        return text
    }

    suspend fun policy(scope: CoroutineScope, vararg lines: String) {
        write(scope = scope, path = "policy://instance.yaml", text = yaml(*lines))
    }

    suspend fun raw(scope: CoroutineScope): Link {
        val id = checkNotNull(read(scope, "state://instance/instance.id")) { "No instance runs" }
        return checkNotNull(courier.connect(Identity.nameOf(host = NAME, id = id), WAIT)) { "No server listens" }
    }

    fun application(
        scope: CoroutineScope,
        recorder: Recorder = Recorder(),
        arguments: List<String> = emptyList(),
        describe: InstanceBuilder.() -> Unit = {},
    ): Application {
        val recording = createAddon(id = "com.acme.recording") {
            extend(ApplicationLoggings, logging)
            if (hasHandler) extend(ApplicationActivations, recorder)
            subscribe(InstanceEvent.TOPIC) { envelope -> recorder.publish(envelope.payload) }
            start { logging }
        }
        val described = platform
        return kiro(scope = scope, arguments = arguments) {
            identity {
                name = NAME
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            failure { sinks { sink("recorded", failures) } }
            kaddon {
                install(recording)
                install(FileSystem) {
                    isStorageMounted = false
                    katalog { mounted(isWritable = false) }
                }
                install(Config) {
                    environment = environment { layer(emptyMap()) }
                    if (isConnected) instance()
                }
                install(Instance) {
                    if (isDescribed) platform = described
                    handoffTimeout = 2.seconds
                    schemes(SCHEME)
                    arguments {
                        flag(MINIMIZED)
                        option(PROFILE)
                    }
                    describe()
                }
            }
        }
    }

    private fun FileSystemBuilder.mounted(isWritable: Boolean) {
        providers.forEach { [scheme, provider] ->
            mount(Scheme.of(scheme)) {
                this.provider = provider
                isReadOnly = !isWritable && scheme in SHARED
            }
        }
    }

    companion object {
        const val NAME: String = "plant"

        private val SCHEMES: List<String> = listOf("config", "state", "system", "policy")

        private val SHARED: Set<String> = setOf("system", "policy")
    }
}

internal val Application.instance: InstanceState get() = checkNotNull(host.addons.find(Instance))
