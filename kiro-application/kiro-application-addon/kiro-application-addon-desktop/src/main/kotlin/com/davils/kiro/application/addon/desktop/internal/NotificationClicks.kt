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

import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.notification.Notification
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kore.core.annotation.DavilsInternal

internal class NotificationClicks(private val telemetry: NotificationTelemetry) {
    private val expected: LinkedHashMap<String, Notification> = LinkedHashMap()
    private var coming: Pair<String, Notification>? = null
    private val waiting: ArrayDeque<suspend DesktopSession.() -> Unit> = ArrayDeque()

    @Volatile
    var session: DesktopSession? = null
        private set

    @Synchronized
    fun attach(session: DesktopSession) {
        this.session = session
        while (waiting.isNotEmpty()) session.launch(waiting.removeFirst())
    }

    @Synchronized
    fun detach(session: DesktopSession) {
        if (this.session === session) this.session = null
    }

    @Synchronized
    fun announce(id: String, notification: Notification) {
        coming = id to notification
    }

    @Synchronized
    fun settle(id: String, isShown: Boolean) {
        val fresh = coming?.second
        coming = null
        expected.remove(id)
        if (!isShown || fresh == null) return
        expected[id] = fresh
        if (expected.size > Limits.MAX_REMEMBERED) expected.remove(expected.keys.first())
    }

    @Synchronized
    fun dismiss(id: String) {
        val isOpen = coming?.first == id
        if (isOpen) settle(id = id, isShown = false)
    }

    @Synchronized
    fun forget(id: String, notification: Notification): Boolean {
        val isReplaced = coming?.first == id
        return expected.remove(id, notification) && !isReplaced
    }

    @Synchronized
    fun actionable(): List<String> {
        val acting = expected.filterValues { notification -> notification.actions.isNotEmpty() }
        return acting.keys.toList()
    }

    fun signal(signal: NotificationSignal) {
        val notification = taken(signal.id)
        when (signal) {
            is NotificationSignal.Activated -> clicked(action = null, run = notification?.activation ?: { show() })
            is NotificationSignal.Pressed -> pressed(signal.button, notification)
            is NotificationSignal.Closed -> Unit
        }
    }

    private fun pressed(button: String, notification: Notification?) {
        val action = notification?.run { actions.firstOrNull { known -> known.id == button } }
        clicked(action = action?.id, run = action?.run ?: { show() })
    }

    private fun clicked(action: String?, run: suspend DesktopSession.() -> Unit) {
        telemetry.clicked(action)
        start(run)
    }

    @Synchronized
    private fun taken(id: String): Notification? {
        val shown = expected.remove(id)
        val fresh = coming?.takeIf { [known, _] -> shown == null && known == id }
        if (fresh != null) coming = null
        return shown ?: fresh?.second
    }

    @Synchronized
    private fun start(run: suspend DesktopSession.() -> Unit) {
        val running = session
        if (running != null) return running.launch(run)
        if (waiting.size >= Limits.MAX_WAITING_CLICKS) waiting.removeFirst()
        waiting.addLast(run)
    }
}
