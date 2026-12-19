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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kiro.application.addon.desktop.DesktopShell
import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.ui.window.tray.TrayNotification
import com.davils.kiro.ui.window.tray.TrayState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DesktopShellImpl(isDescribed: Boolean) : DesktopShell {
    private val shown: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val offered: MutableStateFlow<Boolean> = MutableStateFlow(isDescribed)

    val state: TrayState = TrayState()

    override val trayVisibility: StateFlow<Boolean> = shown.asStateFlow()

    override fun notify(notification: TrayNotification): Boolean {
        val isSent = offered.value && isShort(notification)
        if (isSent) state.sendNotification(notification)
        return isSent
    }

    fun appeared() {
        shown.value = true
    }

    fun disappeared() {
        shown.value = false
    }

    fun withheld() {
        offered.value = false
        disappeared()
    }

    override fun toString(): String = "DesktopShell(trayVisibility=${shown.value})"

    private fun isShort(notification: TrayNotification): Boolean {
        val texts = listOf(notification.title, notification.message)
        return texts.all { text -> text.length <= Limits.MAX_TEXT_LENGTH }
    }
}
