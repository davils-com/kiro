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

package com.davils.kiro.ui.window.accessibility.windows.internal

import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import java.awt.AWTEvent
import java.awt.SystemColor
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.WindowEvent
import java.beans.PropertyChangeListener

private const val HIGH_CONTRAST: String = "win.highContrast.on"

@DavilsPlatformBinding
internal class WindowsPreferences(private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : PreferenceSource {
    override fun watch(): Flow<AccessibilityPreferences?> {
        val found = callbackFlow {
            val toolkit = Toolkit.getDefaultToolkit()
            val read = { val _ = trySend(current(toolkit)) }
            val changed = PropertyChangeListener { read() }
            val focused = AWTEventListener { event -> if (event.id == WindowEvent.WINDOW_GAINED_FOCUS) read() }
            toolkit.addPropertyChangeListener(HIGH_CONTRAST, changed)
            toolkit.addAWTEventListener(focused, AWTEvent.WINDOW_FOCUS_EVENT_MASK)
            read()
            awaitClose {
                toolkit.removePropertyChangeListener(HIGH_CONTRAST, changed)
                toolkit.removeAWTEventListener(focused)
            }
        }
        return found.distinctUntilChanged().flowOn(dispatcher)
    }

    override fun toString(): String = "WindowsPreferences"

    private fun current(toolkit: Toolkit): AccessibilityPreferences? = isolated {
        windowsPreferencesOf(
            isContrastHigh = toolkit.getDesktopProperty(HIGH_CONTRAST) == true,
            isAnimated = WindowsSettings.isAnimated(),
            textPercent = WindowsSettings.textPercent(),
            color = SystemColor::getRGB,
        )
    }.getOrNull()
}
