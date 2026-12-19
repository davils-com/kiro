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

package com.davils.kiro.application.addon.logging

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.logging.internal.KheckLoggingProvider
import com.davils.kiro.application.addon.logging.internal.Overlays
import com.davils.kiro.application.core.logging.ApplicationLoggings
import kotlinx.coroutines.launch
import com.davils.kheck.core.Logging as KheckLogging
import com.davils.kheck.core.health.HealthStatus as KheckStatus

private const val ID: String = "com.davils.kiro.logging"

/**
 * The logging of an application, which runs kheck, configured by [LoggingBuilder] and installed with
 * `install(Logging) { … }` in the `kaddon { }` of `kiro { }`; its id is `com.davils.kiro.logging`.
 *
 * ```
 * kiro {
 *     identity { … }
 *     kaddon {
 *         install(Logging) {
 *             kheck {
 *                 level = LogLevel.Info
 *                 console()
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * The application, its shutdown, its failure handler, its event bus, its host and every addon write through it. The
 * application opens it as soon as its host is described, before any addon starts, whatever the order of the addons is,
 * and hands it the few records written until then. It closes as the last task of the shutdown, after the host and every
 * flushing task of the application, and not when the addon stops, because the host still logs then. Only the record
 * with which the shutdown reports its own end comes later and is dropped; the report of the shutdown holds the same.
 *
 * kheck runs on the dispatcher, with the clocks and in the scope of the application, which also takes its meters. The
 * addon may be unloaded, loaded and reloaded while the host runs; without it the application writes no log. Its health
 * is that of kheck.
 *
 * Another addon lays settings over those of the block through [LoggingOverlays], such as the settings of a file that
 * `logging` in the block of `Config` reads.
 *
 * The instance is the [KheckLogging] of kheck, to change levels, to flush and to read statistics; the application
 * closes it.
 *
 * @since 1.0.0
 */
public val Logging: Addon<LoggingBuilder, LoggingConfiguration, KheckLogging> =
    createAddon(id = ID, configuration = ::LoggingBuilder) {
        val provider = KheckLoggingProvider(configuration)
        extend(ApplicationLoggings, provider)
        health { logging -> statusOf(logging) }
        val overlays = Overlays(extensions = declare(LoggingOverlays), provider = provider)
        start {
            val logging = provider.opened()
            overlays.attach()
            val _ = scope.launch { overlays.follow() }
            logging
        }
    }

private fun statusOf(logging: KheckLogging): HealthStatus {
    val health = logging.health()
    return when (health.status) {
        KheckStatus.Up -> HealthStatus.Up
        KheckStatus.Degraded -> HealthStatus.Degraded
        KheckStatus.Down -> HealthStatus.Down
    }
}
