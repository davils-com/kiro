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

package com.davils.kiro.platform.foreign

import com.davils.kiro.platform.foreign.macos.CocoaSystem
import com.davils.kiro.platform.foreign.macos.NotificationCenter
import com.davils.kiro.platform.foreign.macos.RunLoopThread
import com.davils.kiro.platform.foreign.windows.HeardToasts
import com.davils.kiro.platform.foreign.windows.HeardTransport
import com.davils.kiro.platform.foreign.windows.MediaFoundationReader
import com.davils.kiro.platform.foreign.windows.WaveBytes
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.kiro.platform.foreign.windows.WindowScope
import com.davils.kiro.platform.foreign.windows.WindowsSpeaker
import com.davils.kiro.platform.foreign.windows.WindowsToaster
import com.davils.kiro.platform.foreign.windows.WindowsTransport
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal object LeavingOpen {
    private const val NAME: String = "Kiro test"
    private const val WAIT: Int = 60
    private const val RATE: Int = 48_000

    @JvmStatic
    fun main(arguments: Array<String>) {
        check(arguments.isEmpty() && NativeLibrary.isPresent) { "The native library is not here" }
        val isWindows = System.getProperty("os.name").startsWith("Windows")
        if (isWindows) leaveWindows()
        if (!isWindows) leaveMacos()
    }

    @Suppress("MissingUseCall")
    private fun leaveMacos() {
        val loop = checkNotNull(RunLoopThread.start(WAIT.seconds)) { "There is no run loop" }
        loop.onThread {}
        val observed = CocoaSystem(timeout = 1.minutes).observe(NotificationCenter.Default, NAME) {}
        checkNotNull(observed) { "Nothing is observed" }
    }

    @Suppress("MissingUseCall")
    private fun leaveWindows() {
        val system = Win32System(timeout = 1.minutes)
        val opened = system.window(name = NAME, scope = WindowScope.TopLevel) { _, _, _ -> null }
        val window = checkNotNull(opened) { "There is no window" }
        window.onThread {
            val transport = WindowsTransport(window = window.handle, app = NAME, listener = HeardTransport())
            transport.enable(isPlaying = true, hasNext = true, hasPrevious = true, speed = 1.0)
        }
        val reader = MediaFoundationReader(bytes = WaveBytes.of(), type = "audio/wav", isFilm = false)
        val _ = reader.listen()
        val _ = runCatching { WindowsToaster(application = NAME, listener = HeardToasts()) }
        val speaker = runCatching { WindowsSpeaker(endpoint = null, rate = RATE, channels = 1, places = 0) }
        speaker.onSuccess(WindowsSpeaker::start)
    }
}
