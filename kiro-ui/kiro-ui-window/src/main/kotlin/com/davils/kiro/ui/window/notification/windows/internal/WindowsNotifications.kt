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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.RegistryValue
import com.davils.kiro.platform.foreign.windows.WindowsRegistry
import com.davils.kiro.platform.foreign.windows.WindowsToaster
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
        var opened: WindowsHost? = null
        builtOn(release = { opened?.release() }) {
            withContext(dispatcher) { opened = isolated { hostOf(identity, onSignal) }.getOrNull() }
        }
        return opened?.let { host -> Outcome.Success(host) } ?: Outcome.Failure(NotificationObstacle.NoService)
    }

    override fun toString(): String = "WindowsNotifications"

    private fun hostOf(identity: NotificationIdentity, onSignal: (NotificationSignal) -> Unit): WindowsHost {
        check(NativeLibrary.isPresent) { "The native library of Kiro is not here" }
        val id = identity.applicationId
        val name = RegistryValue.Text(identity.name)
        WindowsRegistry.write(key = "$REGISTRY$id", name = "DisplayName", value = name)
        val reactions = ToastReactions(onSignal)
        val toaster = WindowsToaster(application = id, listener = reactions)
        return WindowsHost(toaster = toaster, reactions = reactions, dispatcher = dispatcher)
    }
}
