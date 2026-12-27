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
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.session.internal.SessionChange
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.audio.session.internal.SessionDisplay
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.MessageWindow
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kiro.platform.foreign.windows.WindowsTransport
import com.davils.kiro.platform.foreign.windows.WindowsTransportListener
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.util.concurrent.CompletableFuture
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@DavilsPlatformBinding
internal class TransportDisplay private constructor(
    private val window: MessageWindow,
    private val transport: WindowsTransport,
    private val clock: SessionClock,
) : SessionDisplay {
    override suspend fun show(change: SessionChange) {
        window.onThread {
            if (change.isContent) describe(clock.state)
            place(change)
        }
    }

    private fun describe(state: SessionState) {
        val now = state.now ?: return transport.clear()
        transport.enable(
            isPlaying = state.isPlaying,
            hasNext = state.hasNext,
            hasPrevious = state.hasPrevious,
            speed = state.speed.toDouble(),
        )
        transport.describe(
            title = now.title,
            artist = now.artist.orEmpty(),
            album = now.album.orEmpty(),
            cover = now.cover?.run { bytes.toByteArray() },
        )
    }

    private fun place(change: SessionChange) {
        val now = clock.state.now ?: return
        val length = now.length
        if (length != null) return transport.place(length = length, position = clock.position)
        if (change.isContent) transport.place(length = Duration.ZERO, position = Duration.ZERO)
    }

    override suspend fun close() {
        window.use { open ->
            val closed = isolated { open.onThread(transport::close) }
            if (closed.isFailure) transport.close()
        }
    }

    companion object {
        fun open(
            app: SessionApp,
            clock: SessionClock,
            timeout: Duration = 5.seconds,
            onCommand: (MediaCommand) -> Unit,
        ): SessionDisplay? {
            if (!NativeLibrary.isPresent) return null
            return window(timeout)?.let { window ->
                val transport = builtOn(window::close) {
                    transportOf(window = window, app = app, listener = TransportCommands(onCommand))
                }
                TransportDisplay(window = window, transport = transport, clock = clock)
            }
        }

        private fun window(timeout: Duration): MessageWindow? =
            Win32System(timeout).window(name = "Kiro Media", scope = WindowScope.TopLevel) { _, _, _ -> null }

        private fun transportOf(
            window: MessageWindow,
            app: SessionApp,
            listener: WindowsTransportListener,
        ): WindowsTransport {
            val made = CompletableFuture<WindowsTransport>()
            builtOn(release = { if (!made.cancel(false)) made.join().close() }) {
                window.onThread {
                    val transport = WindowsTransport(window = window.handle, app = app.name, listener = listener)
                    if (!made.complete(transport)) transport.close()
                }
            }
            return made.join()
        }
    }
}
