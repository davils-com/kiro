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

import com.davils.kiro.platform.foreign.windows.WindowsToaster
import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val ENABLED: Int = 0

internal fun permissionOf(setting: Int?): NotificationPermission {
    val isDenied = setting != null && setting != ENABLED
    return NotificationPermission.Denied.takeIf { isDenied } ?: NotificationPermission.Granted
}

@DavilsPlatformBinding
internal class WindowsHost(
    private val toaster: WindowsToaster,
    private val reactions: ToastReactions,
    private val dispatcher: CoroutineDispatcher,
) : NotificationHost {
    override val capabilities: NotificationCapabilities =
        NotificationCapabilities(hasButtons = true, isReplacing = true, isResponsive = true)

    override suspend fun permission(): NotificationPermission = withContext(dispatcher) {
        permissionOf(isolated(toaster::setting).getOrNull())
    }

    override suspend fun requestPermission(): NotificationPermission = permission()

    override suspend fun show(spec: NotificationSpec): Boolean = withContext(dispatcher) {
        val toast = reactions.expect(spec)
        val sent = isolated { toaster.show(tag = toast.tag, content = ToastXml.of(toast)) }
        if (sent.isFailure) reactions.forget(spec.id)
        sent.isSuccess
    }

    override suspend fun withdraw(id: String) {
        val tag = reactions.forget(id)
        withContext(dispatcher) { val _ = isolated { toaster.remove(tag) } }
    }

    override suspend fun close() {
        withContext(dispatcher) { release() }
    }

    fun release() {
        reactions.close()
        toaster.close()
    }

    override fun toString(): String = "WindowsHost"
}
