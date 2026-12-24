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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds

internal class MprisCommands(private val clock: SessionClock, private val properties: MprisProperties) {
    private val methods: Map<String, (DbusMessage) -> MediaCommand?> = mapOf(
        "Next" to { MediaCommand.Next.takeIf { clock.state.hasNext } },
        "Previous" to { MediaCommand.Previous.takeIf { clock.state.hasPrevious } },
        "Pause" to { loaded(MediaCommand.Pause) },
        "PlayPause" to { loaded(MediaCommand.Toggle) },
        "Stop" to { loaded(MediaCommand.Stop) },
        "Play" to { loaded(MediaCommand.Play) },
        "Seek" to { call -> moved(call.reader().long().microseconds) },
        "SetPosition" to ::placed,
        "OpenUri" to { null },
    )

    fun isKnown(call: DbusMessage): Boolean = call.member in methods

    fun of(call: DbusMessage): MediaCommand? = methods[call.member]?.invoke(call)

    private fun loaded(command: MediaCommand): MediaCommand? = command.takeIf { clock.state.now != null }

    private fun moved(by: Duration): MediaCommand? {
        val length = clock.state.now?.length ?: return null
        val position = clock.position + by
        val isBehind = position > length && clock.state.hasNext
        return MediaCommand.Next.takeIf { isBehind } ?: MediaCommand.Seek(position.coerceIn(Duration.ZERO..length))
    }

    private fun placed(call: DbusMessage): MediaCommand? {
        val reader = call.reader()
        val track = reader.string()
        val position = reader.long().microseconds
        val length = clock.state.now?.length ?: return null
        val isInside = track == properties.trackPath && position in Duration.ZERO..length
        return MediaCommand.Seek(position).takeIf { isInside }
    }
}
