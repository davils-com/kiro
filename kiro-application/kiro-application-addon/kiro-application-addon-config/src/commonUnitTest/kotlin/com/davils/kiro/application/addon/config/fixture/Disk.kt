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

package com.davils.kiro.application.addon.config.fixture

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
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope

internal class Disk(schemes: List<String> = listOf("config", "state")) {
    private val providers: Map<String, KeptProvider> = schemes.associateWith { _ -> KeptProvider() }

    val logging: RecordingLogging = RecordingLogging()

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

    suspend fun names(scope: CoroutineScope, path: String): List<String> {
        val files = fileSystem(scope) { mounted(isWritable = true) }
        val entries = files.list(Path.parse(path)).getOrNull()
        files.close()
        return entries.orEmpty().mapNotNull { entry -> entry.name }
    }

    fun application(scope: CoroutineScope, fatal: Boolean = false, describe: ConfigBuilder.() -> Unit): Application {
        val recording = createAddon(id = "com.acme.logging") {
            extend(ApplicationLoggings, logging)
            start { logging }
        }
        return kiro(scope) {
            identity {
                name = "studio"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            if (fatal) failure { classify { fatal<IllegalStateException>() } }
            kaddon {
                install(recording)
                install(FileSystem) {
                    isStorageMounted = false
                    katalog { mounted(isWritable = false) }
                }
                install(Config, configure = describe)
            }
        }
    }

    suspend fun started(scope: CoroutineScope, describe: ConfigBuilder.() -> Unit): Application {
        val application = application(scope, describe = describe)
        application.start().failureOrNull() shouldBe null
        return application
    }

    suspend fun refused(scope: CoroutineScope, describe: ConfigBuilder.() -> Unit): StartFailure? {
        val application = application(scope, describe = describe)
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
        val SHARED: Set<String> = setOf("system", "policy")
    }
}

internal val Application.configs: Configs get() = checkNotNull(host.addons.find(Config))
