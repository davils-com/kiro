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

package com.davils.kiro.application.addon.logging.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.katalog.core.FileSystem
import com.davils.kheck.core.Reconfiguration
import com.davils.kheck.konfig.loggingConfiguration
import com.davils.kheck.konfig.settings
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.logging.LoggingOverlay
import com.davils.kiro.application.addon.logging.LoggingOverlays
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.davils.kiro.application.addon.filesystem.FileSystem as FileSystemAddon

internal class LoggingConnector(
    environmentPrefix: String?,
    defaults: LoggingSettings,
    onInvalid: OnInvalidText,
) : ConfigConnector {
    private val overlay: LoggingOverlay = LoggingOverlay()
    private val applied: MutableStateFlow<Boolean> = MutableStateFlow(true)

    override val name: String get() = "logging"

    override val configurations: List<ConfigDeclaration<*>> = listOf(
        configurationOf(loggingConfiguration, defaults = defaults) {
            this.environmentPrefix = environmentPrefix
            this.onInvalid = onInvalid
        },
    )

    override val isApplied: Boolean get() = applied.value

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        val _ = requires(Logging)
        extend(LoggingOverlays, overlay)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        val files = checkNotNull(context.addons.find(FileSystemAddon)) { "The addon requires the file system" }
        val settings = configs.await(loggingConfiguration)
        val applying = Applying(files = files, logger = context.logger)
        val first = settings.value.value
        val refusal = applying.apply(first)
        check(refusal == null) { "The logging refused its settings: ${refusal.orEmpty()}" }
        val _ = context.scope.launch { applying.follow(settings.value, applied = first) }
    }

    private inner class Applying(private val files: FileSystem, private val logger: Logger) {
        suspend fun follow(settings: StateFlow<LoggingSettings>, applied: LoggingSettings) {
            var current = applied
            settings.collect { next ->
                if (next != current) change(next)
                current = next
            }
        }

        suspend fun apply(settings: LoggingSettings): String? {
            if (settings.intake != null) {
                write(level = LogLevel.Warn, message = "The section intake of the logging belongs to the code")
            }
            val shown = settings.withoutIntake()
            val result = attempted { overlay.apply { settings(settings = shown, files = files) } }
            val failure = result.exceptionOrNull()
            val rejected = result.getOrNull() as? Reconfiguration.Rejected
            val codes = rejected?.run { report.errors.joinToString { violation -> violation.code.value } }
            return codes ?: failure?.let { thrown -> thrown::class.simpleName.orEmpty() }
        }

        private suspend fun change(settings: LoggingSettings) {
            val refusal = apply(settings)
            applied.value = refusal == null
            if (refusal != null) return refused(refusal)
            write(level = LogLevel.Info, message = "The logging took its settings over")
        }

        private fun refused(codes: String) {
            val _ = isolated {
                logger.log(LogLevel.Error) {
                    field(name = "codes", value = codes)
                    "The logging refused its settings and keeps those before"
                }
            }
        }

        private fun write(level: LogLevel, message: String) {
            val _ = isolated { logger.log(level) { message } }
        }
    }
}

private fun LoggingSettings.withoutIntake(): LoggingSettings = LoggingSettings(
    level = level,
    loggers = loggers,
    masking = masking,
    sampling = sampling,
    enrichment = enrichment,
    sinks = sinks,
)
