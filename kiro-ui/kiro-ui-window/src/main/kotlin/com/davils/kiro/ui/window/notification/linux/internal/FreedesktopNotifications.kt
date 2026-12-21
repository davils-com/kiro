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

package com.davils.kiro.ui.window.notification.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.processVariable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class FreedesktopNotifications(
    private val environment: (String) -> String? = ::processVariable,
    private val timeout: Duration = 3.seconds,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : NotificationHosts {
    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        val path = DbusAddress.of(environment)
        val connection = path?.let { found -> DbusConnection.open(found, dispatcher, timeout) }
        val host = connection?.let { open -> FreedesktopHost(open, identity, onSignal) }
        val isStarted = host?.start(scope) ?: false
        return host?.takeIf { isStarted }?.let { started -> Outcome.Success(started) }
            ?: Outcome.Failure(NotificationObstacle.NoService)
    }

    override fun toString(): String = "FreedesktopNotifications"
}
