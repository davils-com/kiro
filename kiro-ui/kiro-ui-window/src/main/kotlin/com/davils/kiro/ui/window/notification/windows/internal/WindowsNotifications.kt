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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.mapFailure
import com.davils.kore.core.outcome.toOutcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.foreign.MemorySegment

private const val REGISTRY: String = """Software\Classes\AppUserModelId\"""

@DavilsPlatformBinding
internal class WindowsNotifications(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : NotificationHosts {
    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        if (!Foreign.isAllowed) return Outcome.Failure(NotificationObstacle.NoNativeAccess)
        val opened = withContext(dispatcher) { isolated { hostOf(identity, onSignal) } }
        return opened.toOutcome().mapFailure { NotificationObstacle.NoService }
    }

    override fun toString(): String = "WindowsNotifications"

    private fun hostOf(identity: NotificationIdentity, onSignal: (NotificationSignal) -> Unit): WindowsHost {
        val cookie = WindowsRuntime.enter()
        val id = identity.applicationId
        val opened = isolated {
            WindowsRuntime.register(key = "$REGISTRY$id", name = "DisplayName", value = identity.name)
            WindowsHost(
                applicationId = id,
                notifier = notifierOf(id),
                cookie = cookie,
                onSignal = onSignal,
                dispatcher = dispatcher,
            )
        }
        opened.onFailure { WindowsRuntime.leave(cookie) }
        return opened.getOrThrow()
    }

    private fun notifierOf(applicationId: String): MemorySegment =
        WindowsRuntime.factory(ToastInterfaces.MANAGER, ToastInterfaces.managerStatics) { manager ->
            WindowsRuntime.string(applicationId) { id ->
                WindowsRuntime.result(manager, ToastInterfaces.CREATE_NOTIFIER_WITH_ID, id)
            }
        }
}
