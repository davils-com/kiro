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
import com.davils.kiro.platform.foreign.windows.WindowsTransportListener
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

internal class TransportCommands(private val onCommand: (MediaCommand) -> Unit) : WindowsTransportListener {
    override fun pressed(button: Int) {
        buttons[button]?.let(onCommand)
    }

    override fun placed(position: Duration) {
        onCommand(MediaCommand.Seek(position.coerceAtLeast(Duration.ZERO)))
    }

    private companion object {
        val buttons: Map<Int, MediaCommand> = mapOf(
            0 to MediaCommand.Play,
            1 to MediaCommand.Pause,
            2 to MediaCommand.Stop,
            6 to MediaCommand.Next,
            7 to MediaCommand.Previous,
        )
    }
}
