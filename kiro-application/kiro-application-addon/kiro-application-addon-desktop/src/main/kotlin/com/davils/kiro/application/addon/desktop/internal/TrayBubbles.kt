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

import com.davils.kiro.application.addon.desktop.notification.NotificationRoute
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.tray.TrayNotification
import com.davils.kiro.ui.window.tray.TrayNotificationType
import com.davils.kiro.ui.window.tray.TrayState
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class TrayBubbles(id: String, private val isDescribed: Boolean) {
    private val offers: MutableStateFlow<Boolean> = MutableStateFlow(isDescribed)

    val state: TrayState = TrayState(id)

    val offered: StateFlow<Boolean> = offers.asStateFlow()

    val isOffered: Boolean get() = offers.value

    val route: NotificationRoute
        get() = NotificationRoute.Tray.takeIf { isOffered } ?: NotificationRoute.None

    fun follow(isShown: Boolean) {
        offers.value = isDescribed && isShown
    }

    fun show(spec: NotificationSpec) {
        state.sendNotification(
            TrayNotification(title = spec.title, message = spec.message, type = typeOf(spec.urgency)),
        )
    }
}

private fun typeOf(urgency: NotificationUrgency): TrayNotificationType = when (urgency) {
    NotificationUrgency.Low -> TrayNotificationType.None
    NotificationUrgency.Normal -> TrayNotificationType.Info
    NotificationUrgency.Critical -> TrayNotificationType.Warning
}
