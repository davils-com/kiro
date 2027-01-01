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

package com.davils.kiro.application.addon.config.internal

import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class ConfigLog(private val logger: Logger) {
    fun opened(configurations: Int, profiles: List<String>, isEnforced: Boolean) {
        write(LogLevel.Info) {
            field(name = "configurations", value = configurations)
            field(name = "profiles", value = profiles.joinToString())
            field(name = "policy", value = isEnforced)
            "The configurations opened"
        }
    }

    fun moved(configuration: String) {
        write(LogLevel.Info) {
            field(name = CONFIGURATION, value = configuration)
            "The text of a configuration moved to its new place"
        }
    }

    fun kept(configuration: String) {
        write(LogLevel.Warn) {
            field(name = CONFIGURATION, value = configuration)
            "A text under a former id of a configuration is left alone, because there is one under its id"
        }
    }

    fun misplaced(configuration: String, place: String, found: String) {
        write(LogLevel.Warn) {
            field(name = CONFIGURATION, value = configuration)
            field(name = "place", value = place)
            field(name = "found", value = found)
            "A text of an administrator is not where the configuration reads it from"
        }
    }

    fun held(configuration: String) {
        write(LogLevel.Warn) {
            field(name = CONFIGURATION, value = configuration)
            "A text of the user is not valid, so its last valid one stays in force below the policy"
        }
    }

    fun waiting(configuration: String, values: Int) {
        write(LogLevel.Info) {
            field(name = CONFIGURATION, value = configuration)
            field(name = "values", value = values)
            "A change of a configuration waits for the next start"
        }
    }

    fun refused(configuration: String, outcome: String) {
        write(LogLevel.Error) {
            field(name = CONFIGURATION, value = configuration)
            field(name = "outcome", value = outcome)
            "A configuration could not be opened"
        }
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { logger.log(level) { event() } }
    }

    private companion object {
        const val CONFIGURATION: String = "configuration"
    }
}
