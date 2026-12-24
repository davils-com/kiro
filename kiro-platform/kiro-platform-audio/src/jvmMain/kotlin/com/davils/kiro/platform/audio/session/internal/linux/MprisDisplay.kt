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

import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.internal.SessionChange
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.audio.session.internal.SessionDisplay
import com.davils.kiro.platform.audio.session.internal.linux.MprisValue.Companion.write
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal

internal class MprisDisplay(
    private val connection: DbusConnection,
    private val clock: SessionClock,
    private val properties: MprisProperties,
    private val covers: MprisCovers,
) : SessionDisplay {
    private var shown: NowPlaying? = null
    private var tracks: Long = 0

    override suspend fun show(change: SessionChange) {
        if (change.isContent) {
            turn(clock.state.now)
            val changed = properties.of(Mpris.PLAYER).orEmpty() - Mpris.POSITION
            emit(interfaceName = Mpris.PROPERTIES, member = "PropertiesChanged", signature = "sa{sv}as") {
                string(Mpris.PLAYER)
                write(changed)
                strings(emptyList())
            }
        }
        if (!change.isJump) return
        val position = clock.position.inWholeMicroseconds
        emit(interfaceName = Mpris.PLAYER, member = "Seeked", signature = "x") { long(position) }
    }

    override suspend fun close() {
        connection.close()
        covers.close()
    }

    private suspend fun emit(interfaceName: String, member: String, signature: String, write: DbusWriter.() -> Unit) {
        val _ = connection.emit(
            path = Mpris.PATH,
            interfaceName = interfaceName,
            member = member,
            signature = signature,
            write = write,
        )
    }

    private suspend fun turn(now: NowPlaying?) {
        val isSame = now?.title == shown?.title && now?.length == shown?.length
        if (!isSame) tracks++
        shown = now
        properties.turnTo(track = tracks, cover = covers.addressOf(now?.cover))
    }
}
