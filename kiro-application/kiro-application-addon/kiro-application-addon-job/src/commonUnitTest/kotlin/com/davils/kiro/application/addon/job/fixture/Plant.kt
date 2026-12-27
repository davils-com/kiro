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

package com.davils.kiro.application.addon.job.fixture

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.StartFailure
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
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.job.JobBoard
import com.davils.kiro.application.addon.job.Jobs
import com.davils.kiro.application.addon.job.JobsBuilder
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.knot.environment.environment
import com.davils.knot.testing.RecordingFailureSink
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import com.davils.kron.core.JobId
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

internal class Plant(
    val time: VirtualTime? = null,
    private val dispatcher: CoroutineDispatcher = time?.dispatcher ?: Dispatchers.Default,
) {
    private val providers: Map<String, KeptProvider> = SCHEMES.associateWith { _ -> KeptProvider() }

    val logging: RecordingLogging = RecordingLogging()

    val failures: RecordingFailureSink = RecordingFailureSink()

    val state: KeptProvider get() = providers.getValue("state")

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

    suspend fun delete(scope: CoroutineScope, path: String) {
        val files = fileSystem(scope) { mounted(isWritable = true) }
        files.delete(Path.parse(path)).getOrThrow()
        files.close()
    }

    fun recordsOf(message: String, id: JobId): Int = logging.logger.records.count { record ->
        record.message == message && "${record.fields["job"]}".trim('"') == id.value
    }

    fun application(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        more: HostBuilder.() -> Unit = {},
        describe: JobsBuilder.() -> Unit = {},
    ): Application {
        val recording = createAddon(id = "com.acme.recording") {
            extend(ApplicationLoggings, logging)
            start { logging }
        }
        return kiro(scope = scope, dispatcher = dispatcher) {
            telemetry {
                time?.let { virtual ->
                    clock = virtual
                    timeSource = virtual.source
                }
            }
            identity {
                name = "plant"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            failure { sinks { sink("recorded", failures) } }
            kaddon {
                install(recording)
                install(FileSystem) {
                    isStorageMounted = false
                    katalog { mounted(isWritable = false) }
                }
                config?.let { block ->
                    install(Config) {
                        environment = environment { layer(emptyMap()) }
                        block()
                    }
                }
                install(Jobs, configure = describe)
                more()
            }
        }
    }

    suspend fun started(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        more: HostBuilder.() -> Unit = {},
        describe: JobsBuilder.() -> Unit = {},
    ): Application {
        val application = application(scope = scope, config = config, more = more, describe = describe)
        application.start().failureOrNull() shouldBe null
        return application
    }

    suspend fun refused(
        scope: CoroutineScope,
        config: (ConfigBuilder.() -> Unit)? = null,
        describe: JobsBuilder.() -> Unit = {},
    ): StartFailure? {
        val application = application(scope = scope, config = config, describe = describe)
        val failure = application.start().failureOrNull()
        val _ = application.stop()
        return failure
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
    }
}

internal val Application.board: JobBoard get() = checkNotNull(host.addons.find(Jobs))
