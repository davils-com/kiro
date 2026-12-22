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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.tray.TrayHost
import com.davils.kiro.ui.window.tray.TraySpec
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal class StatusNotifierHost(
    private val hosts: NotificationHosts = NotificationHosts.System,
    private val trayOf: () -> StatusNotifierTray = ::StatusNotifierTray,
) : TrayHost {
    @Composable
    override fun Show(scope: ApplicationScope, spec: TraySpec, onSupport: (Boolean) -> Unit) {
        val tray = remember(this) { trayOf() }
        val current by rememberUpdatedState(spec)
        val currentOnSupport by rememberUpdatedState(onSupport)
        LaunchedEffect(tray) { snapshotFlow { contentOf(current) }.collect(tray::update) }
        LaunchedEffect(tray) { tray.run { isShown -> currentOnSupport(isShown) } }
        LaunchedEffect(spec.state, spec.id) {
            val bubbles = NotifierBubbles(hosts = hosts, id = current.id, scope = this)
            try {
                spec.state.notifications.collect { notification -> bubbles.show(notification, current.tooltip) }
            } finally {
                withContext(NonCancellable) { bubbles.close() }
            }
        }
    }

    override fun toString(): String = "StatusNotifierHost"

    private fun contentOf(spec: TraySpec): TrayContent = TrayContent(
        id = spec.id,
        tooltip = spec.tooltip,
        pixmaps = TrayPixmaps.of(spec.icon),
        entries = spec.entries,
        onAction = spec.onAction,
    )
}
