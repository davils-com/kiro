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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kiro.application.core.Application
import com.davils.knot.failure.FailureOrigin
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log

internal class Calls(private val application: Application) : Containment {
    private val logger: Logger = application.logger.child(LOGGER)

    override fun contained(name: String, action: () -> Unit) {
        val called = isolated { action() }
        called.onFailure { failure -> failed(name = name, failure = failure) }
    }

    fun withoutTray() {
        val _ = isolated { logger.log(LogLevel.Warn) { "The desktop offers no tray" } }
    }

    fun failed(name: String, failure: Throwable) {
        application.failures.submit(failure, FailureOrigin.Component(kind = ORIGIN, name = name))
        val _ = isolated {
            logger.log(LogLevel.Warn) {
                field(name = "call", value = name)
                field(name = "cause", value = failure::class.simpleName.orEmpty())
                "Code of the application failed and was contained"
            }
        }
    }

    private companion object {
        const val ORIGIN: String = "desktop"
        const val LOGGER: String = "kiro.desktop"
    }
}
