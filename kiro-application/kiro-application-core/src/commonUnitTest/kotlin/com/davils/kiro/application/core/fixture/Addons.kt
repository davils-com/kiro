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

package com.davils.kiro.application.core.fixture

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.core.logging.LoggingProvider
import com.davils.kiro.application.core.process.ApplicationProcesses
import com.davils.kiro.application.core.process.ProcessProvider
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.kiro.application.core.ui.ApplicationInterfaces

internal const val LOGGING_ID: String = "com.acme.logging"

internal const val PROCESS_ID: String = "com.acme.process"

internal const val INTERFACE_ID: String = "com.acme.interface"

internal fun loggingAddon(
    provider: LoggingProvider,
    id: String = LOGGING_ID,
): Addon<UnconfiguredBuilder, Unconfigured, LoggingProvider> = createAddon(id = id) {
    extend(ApplicationLoggings, provider)
    start { provider }
}

internal fun processAddon(
    provider: ProcessProvider,
    id: String = PROCESS_ID,
): Addon<UnconfiguredBuilder, Unconfigured, ProcessProvider> = createAddon(id = id) {
    extend(ApplicationProcesses, provider)
    start { provider }
}

internal fun interfaceAddon(
    shown: ApplicationInterface,
    id: String = INTERFACE_ID,
): Addon<UnconfiguredBuilder, Unconfigured, ApplicationInterface> = createAddon(id = id) {
    extend(ApplicationInterfaces, shown)
    start { shown }
}
