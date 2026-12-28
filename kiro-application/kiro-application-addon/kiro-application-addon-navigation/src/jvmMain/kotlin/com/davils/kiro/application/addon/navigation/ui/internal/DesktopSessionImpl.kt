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

package com.davils.kiro.application.addon.navigation.ui.internal

import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.core.Application
import com.davils.knot.failure.FailureOrigin
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class DesktopSessionImpl(
    override val application: Application,
    override val router: Router,
    private val main: WindowKind<*>,
    private val scope: CoroutineScope,
) : DesktopSession {
    override fun show() {
        val windows = router.windows
        val window = windows.focused.value ?: windows.windows.value.firstOrNull()
        if (window != null) {
            val _ = windows.focus(window)
            return
        }
        val _ = scope.launch { val _ = windows.open(main) }
    }

    override fun quit() {
        val _ = scope.launch { val _ = close() }
    }

    suspend fun close(): Boolean {
        val result = router.windows.closeAll(LeaveReason.Exit)
        if (result != WindowCloseResult.Closed) return false
        val _ = application.stop()
        return true
    }

    override fun launch(action: suspend DesktopSession.() -> Unit) {
        call(name = ACTION, action = action)
    }

    fun call(name: String, action: suspend DesktopSession.() -> Unit) {
        val _ = scope.launch {
            val called = attempted { action() }
            called.onFailure { failure -> report(name = name, failure = failure) }
        }
    }

    private fun report(name: String, failure: Throwable) {
        application.failures.submit(failure, FailureOrigin.Component(kind = ORIGIN, name = name))
        val logger = application.logger.child(LOGGER)
        val _ = isolated {
            logger.log(LogLevel.Warn) {
                field(name = "call", value = name)
                field(name = "cause", value = failure::class.simpleName.orEmpty())
                "Code of the application failed and was contained"
            }
        }
    }

    override fun toString(): String = "DesktopSession($application)"

    private companion object {
        const val ACTION: String = "session"
        const val ORIGIN: String = "navigation"
        const val LOGGER: String = "kiro.navigation"
    }
}
