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

package com.davils.kiro.platform.audio.session.internal.linux

internal object Mpris {
    const val PATH: String = "/org/mpris/MediaPlayer2"
    const val ROOT: String = "org.mpris.MediaPlayer2"
    const val PLAYER: String = "org.mpris.MediaPlayer2.Player"
    const val PROPERTIES: String = "org.freedesktop.DBus.Properties"
    const val INTROSPECTABLE: String = "org.freedesktop.DBus.Introspectable"
    const val PEER: String = "org.freedesktop.DBus.Peer"
    const val BUS: String = "org.freedesktop.DBus"
    const val BUS_PATH: String = "/org/freedesktop/DBus"
    const val POSITION: String = "Position"
    const val TRACK: String = "$PATH/Track/"
    const val NO_TRACK: String = "/org/mpris/MediaPlayer2/TrackList/NoTrack"
}
