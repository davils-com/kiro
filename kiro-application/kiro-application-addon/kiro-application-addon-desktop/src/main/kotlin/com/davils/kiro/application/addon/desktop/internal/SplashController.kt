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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.RememberObserver
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerLifetime
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val CONTROLLER: String = "splash-controller"

private val LIMIT: Duration = 5.seconds

internal class SplashController<C : Controller>(
    val controller: C,
    composition: CoroutineScope,
    private val calls: Calls?,
) : RememberObserver {
    private val scope: CoroutineScope =
        CoroutineScope(composition.coroutineContext.minusKey(Job) + SupervisorJob())
    private val lifetime: ControllerLifetime =
        ControllerLifetime(controller = controller, scope = scope, onFailure = ::report)

    fun start() {
        val started = isolated { lifetime.start() }
        started.onFailure(::report)
    }

    override fun onRemembered() = Unit

    override fun onForgotten() {
        stop()
    }

    override fun onAbandoned() {
        stop()
    }

    private fun stop() {
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val stopped = Patience().wait(LIMIT) { lifetime.stop() }
            val isCompleted = stopped?.isSuccess == true
            if (!isCompleted) report(stopped?.exceptionOrNull() ?: IllegalStateException(TOO_LONG))
            scope.cancel()
        }
    }

    private fun report(cause: Throwable) {
        calls?.failed(name = CONTROLLER, failure = cause)
    }

    private companion object {
        const val TOO_LONG: String = "The controller of the splash screen did not stop in time"
    }
}
