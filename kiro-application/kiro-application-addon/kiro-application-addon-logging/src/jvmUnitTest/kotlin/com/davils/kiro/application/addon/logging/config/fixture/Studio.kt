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

package com.davils.kiro.application.addon.logging.config.fixture

import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kheck.core.LoggingBuilder
import com.davils.kheck.core.sink.custom.sink
import com.davils.kheck.testing.CapturingSink
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.logging.config.logging
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.single

internal const val MEMORY: String = "memory"

internal class Studio(private val root: DiskDirectory) {
    val sink: CapturingSink = CapturingSink()

    suspend fun text(): DiskFile {
        val directory = root.walk { include("**/config") }.single()
        return root.disk.file(directory.path.resolve("logging.yaml"))
    }

    suspend fun application(
        scope: CoroutineScope,
        kheck: LoggingBuilder.() -> Unit = { sink(MEMORY, sink) },
        shared: DiskDirectory? = null,
        config: ConfigBuilder.() -> Unit = { logging() },
    ): Application {
        val place = HostPath.parse("${root.realPath()}")
        val enforced = shared?.let { directory -> HostPath.parse("${directory.realPath()}") }
        return kiro(scope) {
            identity {
                name = "studio"
                version = SemanticVersion(major = 1, minor = 0, patch = 0)
            }
            kaddon {
                install(Logging) { kheck(kheck) }
                install(FileSystem) {
                    changeablePolicy = ChangeablePolicy.Warn
                    directories(shared = enforced) { portableRoot = place }
                }
                install(Config, configure = config)
            }
        }
    }

    suspend fun write(scope: CoroutineScope, content: String) {
        val preparing = application(scope) {}
        preparing.start().failureOrNull() shouldBe null
        val _ = preparing.stop()
        text().write(content)
    }
}
