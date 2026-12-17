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

package com.davils.kiro.application.core

import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import kotlin.time.Duration

private const val LOGGER: String = "kiro.application"
private const val PLUGINS: String = "kiro.plugin"
private const val APPLICATION: String = "application"
private const val PLUGIN: String = "plugin"
private const val UNKNOWN: String = "unknown"

internal class ApplicationLog(private val root: Logger, private val identity: ApplicationIdentity) {
    private val logger: Logger = isolated { root.child(LOGGER) }.getOrDefault(Logger.None)

    fun pluginLogger(plugin: String): Logger = isolated { root.child(PLUGINS).child(plugin) }.getOrDefault(Logger.None)

    fun started(plugins: Int, elapsed: Duration) {
        write(LogLevel.Info) {
            named()
            field(name = "plugins", value = plugins)
            duration(name = "elapsed", value = elapsed)
            "The application started"
        }
    }

    fun startFailed(failure: StartFailure) {
        write(LogLevel.Error) {
            named()
            field(name = "failure", value = failure.toString())
            "The application failed to start"
        }
    }

    fun pluginFailed(plugin: String, cause: Throwable) {
        write(LogLevel.Error) {
            named()
            field(name = PLUGIN, value = plugin)
            field(name = "cause", value = cause::class.simpleName ?: UNKNOWN)
            "A coroutine of a plugin failed"
        }
    }

    fun stopping() {
        write(LogLevel.Info) {
            named()
            "The application is stopping"
        }
    }

    fun stopped() {
        write(LogLevel.Info) {
            named()
            "The application stopped"
        }
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val isEnabled = isolated { logger.isEnabled(level) }.getOrDefault(false)
        if (!isEnabled) return
        val _ = isolated { logger.log(level) { event() } }
    }

    private fun LogEventBuilder.named() {
        field(name = APPLICATION, value = identity.name)
    }
}
