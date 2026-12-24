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

package com.davils.kiro.platform.audio.session

import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.audio.session.internal.DisplayControls
import com.davils.kiro.platform.audio.session.internal.linux.MprisControls
import com.davils.kiro.platform.audio.session.internal.macos.NowPlayingDisplay
import com.davils.kiro.platform.audio.session.internal.windows.TransportDisplay
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Returns Now Playing on macOS, the System Media Transport Controls on Windows and MPRIS on Linux.
 *
 * macOS and Windows need `--enable-native-access`. macOS passes on its media keys only to an application with a window.
 *
 * @return the controls.
 * @since 1.0.0
 */
public actual fun systemMediaControls(): MediaControls = controlsOf()

private fun controlsOf(dispatcher: CoroutineDispatcher = Dispatchers.IO): MediaControls {
    if (DesktopSystem.current == DesktopSystem.Linux) return MprisControls()
    return DisplayControls(dispatcher) { app, clock, onCommand ->
        when (DesktopSystem.current) {
            DesktopSystem.MacOs -> NowPlayingDisplay.open(clock = clock, onCommand = onCommand)
            DesktopSystem.Windows -> TransportDisplay.open(app = app, clock = clock, onCommand = onCommand)
            DesktopSystem.Linux, DesktopSystem.Unknown -> null
        }
    }
}
