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

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope

private const val FRAMEWORK: String = "/System/Library/Frameworks/UserNotifications.framework/UserNotifications"

@DavilsPlatformBinding
internal object MacosNotifications : NotificationHosts {
    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        if (!Foreign.isAllowed) return Outcome.Failure(NotificationObstacle.NoNativeAccess)
        val opened = isolated { hostOf(onSignal) }
        return opened.getOrDefault(Outcome.Failure(NotificationObstacle.NoService))
    }

    override fun toString(): String = "MacosNotifications"

    private fun hostOf(onSignal: (NotificationSignal) -> Unit): Outcome<NotificationHost, NotificationObstacle> =
        ObjectiveC.pooled {
            val bundle = ObjectiveC.ask(ObjectiveC.type("NSBundle"), "mainBundle")
            val path = ObjectiveC.text(ObjectiveC.ask(bundle, "bundlePath"))
            val id = ObjectiveC.text(ObjectiveC.ask(bundle, "bundleIdentifier"))
            val center = Unit.takeIf { isApplication(path = path, id = id) }?.let { centerOf(onSignal) }
            center ?: Outcome.Failure(NotificationObstacle.NoBundle)
        }

    private fun centerOf(onSignal: (NotificationSignal) -> Unit): Outcome<NotificationHost, NotificationObstacle> {
        val _ = Foreign.library(FRAMEWORK)
        val center = ObjectiveC.ask(ObjectiveC.type("UNUserNotificationCenter"), "currentNotificationCenter")
        MacosCallbacks.attach(center = center, onSignal = onSignal)
        return Outcome.Success(MacosHost(center))
    }
}
