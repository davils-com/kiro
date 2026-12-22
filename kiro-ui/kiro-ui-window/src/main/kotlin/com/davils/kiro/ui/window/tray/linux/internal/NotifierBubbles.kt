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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.tray.TrayNotification
import com.davils.kiro.ui.window.tray.TrayNotificationType
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope

internal class NotifierBubbles(
    private val hosts: NotificationHosts,
    private val id: String,
    private val scope: CoroutineScope,
) {
    private var host: NotificationHost? = null
    private var count: Int = 0

    suspend fun show(notification: TrayNotification, name: String) {
        val open = host ?: hosts.open(NotificationIdentity(id, name), scope) {}.getOrNull()
        host = open
        count += 1
        val spec = NotificationSpec(
            id = "$id-$count",
            title = notification.title,
            message = notification.message,
            urgency = urgencyOf(notification.type),
            isSilent = false,
            buttons = emptyList(),
        )
        val _ = open?.show(spec)
    }

    suspend fun close() {
        host?.close()
    }

    override fun toString(): String = "NotifierBubbles(count=$count)"

    private fun urgencyOf(type: TrayNotificationType): NotificationUrgency = when (type) {
        TrayNotificationType.None -> NotificationUrgency.Low
        TrayNotificationType.Info -> NotificationUrgency.Normal
        TrayNotificationType.Warning -> NotificationUrgency.Normal
        TrayNotificationType.Error -> NotificationUrgency.Critical
    }
}
