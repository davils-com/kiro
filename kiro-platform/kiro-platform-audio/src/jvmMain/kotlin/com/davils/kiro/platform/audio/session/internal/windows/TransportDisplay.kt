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

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.internal.SessionChange
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.audio.session.internal.SessionDisplay
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.MessageWindow
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

@DavilsPlatformBinding
internal class TransportDisplay private constructor(
    private val window: MessageWindow,
    private val transport: Transport,
    private val clock: SessionClock,
) : SessionDisplay {
    override suspend fun show(change: SessionChange) {
        window.onThread {
            if (change.isContent) transport.show(clock.state)
            val length = clock.state.run { now?.length }
            if (length != null) transport.place(length = length, position = clock.position)
        }
    }

    override suspend fun close() {
        window.use { open -> open.onThread(transport::close) }
    }

    companion object {
        fun open(app: SessionApp, clock: SessionClock, onCommand: (MediaCommand) -> Unit): SessionDisplay? {
            if (!Foreign.isAllowed) return null
            return window()?.let { window ->
                val transport = builtOn(window::close) {
                    window.onThread { Transport.open(app = app, window = window.handle, onCommand = onCommand) }
                }
                TransportDisplay(window = window, transport = transport, clock = clock)
            }
        }

        private fun window(): MessageWindow? =
            Win32System().window(name = "Kiro Media", scope = WindowScope.TopLevel) { _, _, _ -> null }
    }
}
