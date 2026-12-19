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

package com.davils.kiro.application.addon.config.crash.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.crash.CrashReportsConfiguration
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.failure.ApplicationFailureSinks

internal class CrashReportConnector(configuration: CrashReportsConfiguration) : ConfigConnector {
    private val sink: CrashFileSink = CrashFileSink(configuration)

    override val name: String get() = "crash-reports"

    override val configurations: List<ConfigDeclaration<*>> get() = emptyList()

    override val isApplied: Boolean get() = sink.isWorking

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        extend(ApplicationFailureSinks, sink)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        val files = checkNotNull(context.addons.find(FileSystem)) { "The addon requires the file system" }
        sink.open(files = files, clock = context.clock)
    }
}
