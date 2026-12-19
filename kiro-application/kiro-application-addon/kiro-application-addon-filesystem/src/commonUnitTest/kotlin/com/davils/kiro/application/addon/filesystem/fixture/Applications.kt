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

package com.davils.kiro.application.addon.filesystem.fixture

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kore.core.version.SemanticVersion
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

internal const val APPLICATION: String = "studio"

internal fun studio(
    scope: CoroutineScope,
    logging: RecordingLogging = RecordingLogging(),
    addons: HostBuilder.() -> Unit,
): Application {
    val addon = createAddon(id = "com.acme.logging") {
        extend(ApplicationLoggings, logging)
        start { logging }
    }
    return kiro(scope) {
        identity {
            name = APPLICATION
            version = SemanticVersion(major = 1, minor = 0, patch = 0)
        }
        kaddon {
            install(addon)
            addons()
        }
    }
}

internal suspend fun <T> scoped(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend (CoroutineScope) -> T,
): T {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        return withContext(dispatcher) { block(scope) }
    } finally {
        scope.cancel()
    }
}
