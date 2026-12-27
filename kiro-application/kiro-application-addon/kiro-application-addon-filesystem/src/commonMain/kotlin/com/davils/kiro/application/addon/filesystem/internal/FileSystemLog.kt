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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.core.path.Scheme
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class FileSystemLog(private val logger: Logger) {
    fun opened(backend: String, mounts: Int) {
        write(LogLevel.Info) {
            field(name = "backend", value = backend)
            field(name = "mounts", value = mounts)
            "The file system opened"
        }
    }

    fun unreachable(area: Scheme, failure: String) {
        write(LogLevel.Error) {
            field(name = "area", value = area.value)
            field(name = "failure", value = failure)
            "The storage of the application cannot be reached"
        }
    }

    fun volatile() {
        write(LogLevel.Warn) { "The storage of the application is in memory and is lost when the application ends" }
    }

    fun changeablePolicy() {
        write(LogLevel.Warn) { "The user of the application can change the directory of the policy" }
    }

    fun uncheckedPolicy() {
        write(LogLevel.Warn) { "The policy of an administrator could not be checked" }
    }

    fun trustedPolicy() {
        write(LogLevel.Info) { "The policy of an administrator can be trusted again" }
    }

    fun fleeting() {
        write(LogLevel.Warn) { "The browser may delete the storage of the application when space runs short" }
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { logger.log(level) { event() } }
    }
}
