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
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

@DavilsPlatformBinding
internal class Transport private constructor(
    private val app: SessionApp,
    private val controls: ComObject,
    private val timeline: ComObject,
    onCommand: (MediaCommand) -> Unit,
) {
    private val pressed = ComSubscription(target = controls, adding = ADD_PRESSED, shape = PRESSED_LISTENER) { event ->
        buttons[integerOf(event)]?.let(onCommand)
    }

    private val placed = builtOn(pressed::close) {
        ComSubscription(target = timeline, adding = ADD_PLACED, shape = PLACED_LISTENER) { event ->
            onCommand(MediaCommand.Seek(durationOf(event)))
        }
    }

    fun show(state: SessionState) {
        val now = state.now
        val isLoaded = now != null
        listOf(PUT_ENABLED, PUT_PLAY, PUT_PAUSE, PUT_STOP).forEach { method -> controls.call(method, bit(isLoaded)) }
        controls.call(PUT_NEXT, bit(isLoaded && state.hasNext))
        controls.call(PUT_PREVIOUS, bit(isLoaded && state.hasPrevious))
        val status = PLAYING.takeIf { state.isPlaying } ?: PAUSED
        controls.call(PUT_STATUS, status.takeIf { isLoaded } ?: CLOSED)
        timeline.call(PUT_SPEED, state.speed.toDouble())
        controls.ask(GET_UPDATER).use { updater ->
            updater.call(CLEAR)
            now?.let { shown -> describe(updater, shown) }
            updater.call(UPDATE)
        }
    }

    fun place(length: Duration, position: Duration) {
        WindowsRuntime.instance(name = TIMELINE_NAME, shape = TIMELINE).use { place ->
            place.call(PUT_END, ticksOf(length))
            place.call(PUT_LAST_SEEK, ticksOf(length))
            place.call(PUT_POSITION, ticksOf(position))
            timeline.call(UPDATE_TIMELINE, place.address)
        }
    }

    fun close() {
        val steps = listOf(
            { controls.call(PUT_ENABLED, 0) },
            pressed::close,
            placed::close,
            timeline::close,
            controls::close,
        )
        steps.forEach { step -> isolated(step) }
    }

    private fun describe(updater: ComObject, now: NowPlaying) {
        updater.call(PUT_TYPE, MUSIC)
        put(updater, PUT_APP, app.name)
        updater.ask(GET_MUSIC).use { music ->
            put(music, PUT_TITLE, now.title)
            put(music, PUT_ARTIST, now.artist.orEmpty())
            WindowsRuntime.shaped(music, MUSIC_ALBUM).use { album -> put(album, PUT_ALBUM, now.album.orEmpty()) }
        }
        now.cover?.let { cover -> picture(updater, cover) }
    }

    private fun picture(updater: ComObject, cover: AudioCover) {
        WindowsRuntime.stream(cover.bytes.toByteArray(), STREAM).use { stream ->
            WindowsRuntime.factory(name = REFERENCE_NAME, shape = REFERENCES).use { references ->
                references.ask(FROM_STREAM, stream.address).use { picture -> updater.call(PUT_COVER, picture.address) }
            }
        }
    }

    private fun put(target: ComObject, method: Int, text: String) {
        WindowsRuntime.text(text) { value -> target.call(method, value) }
    }

    companion object {
        private const val CONTROLS_NAME: String = "Windows.Media.SystemMediaTransportControls"
        private const val TIMELINE_NAME: String = "Windows.Media.SystemMediaTransportControlsTimelineProperties"
        private const val REFERENCE_NAME: String = "Windows.Storage.Streams.RandomAccessStreamReference"

        private const val INTEROP: String = "ddb0472d-c911-4a1f-86d9-dc3d71a95f5a"
        private const val CONTROLS: String = "99fa3ff4-1742-42a6-902e-087d41f965ec"
        private const val TIMELINE_CONTROLS: String = "ea98d2f6-7f3c-4af2-a586-72889808efb1"
        private const val TIMELINE: String = "5125316a-c3a2-475b-8507-93534dc88f15"
        private const val MUSIC_ALBUM: String = "00368462-97d3-44b9-b00f-008afcefaf18"
        private const val REFERENCES: String = "857309dc-3fbf-4e7d-986f-ef3b1a07a964"
        private const val STREAM: String = "905a0fe1-bc53-11df-8c49-001e4fc686da"
        private const val PRESSED_LISTENER: String = "0557e996-7b23-5bae-aa81-ea0d671143a4"
        private const val PLACED_LISTENER: String = "44e34f15-bdc0-50a7-ace4-39e91fb753f1"

        private const val FIRST: Int = 6
        private const val GET_FOR_WINDOW: Int = FIRST

        private const val PUT_STATUS: Int = 7
        private const val GET_UPDATER: Int = 8
        private const val PUT_ENABLED: Int = 11
        private const val PUT_PLAY: Int = 13
        private const val PUT_STOP: Int = 15
        private const val PUT_PAUSE: Int = 17
        private const val PUT_PREVIOUS: Int = 25
        private const val PUT_NEXT: Int = 27
        private const val ADD_PRESSED: Int = 32

        private const val PUT_SPEED: Int = 11
        private const val UPDATE_TIMELINE: Int = 12
        private const val ADD_PLACED: Int = 13

        private const val PUT_TYPE: Int = 7
        private const val PUT_APP: Int = 9
        private const val PUT_COVER: Int = 11
        private const val GET_MUSIC: Int = 12
        private const val CLEAR: Int = 16
        private const val UPDATE: Int = 17

        private const val PUT_TITLE: Int = 7
        private const val PUT_ARTIST: Int = 11
        private const val PUT_ALBUM: Int = 7

        private const val PUT_END: Int = 9
        private const val PUT_LAST_SEEK: Int = 13
        private const val PUT_POSITION: Int = 15

        private const val FROM_STREAM: Int = 8

        private const val CLOSED: Int = 0
        private const val PLAYING: Int = 3
        private const val PAUSED: Int = 4
        private const val MUSIC: Int = 1

        private const val TICK: Long = 100

        private const val NEXT: Int = 6
        private const val PREVIOUS: Int = 7

        private val buttons: Map<Int, MediaCommand> = mapOf(
            0 to MediaCommand.Play,
            1 to MediaCommand.Pause,
            2 to MediaCommand.Stop,
            NEXT to MediaCommand.Next,
            PREVIOUS to MediaCommand.Previous,
        )

        fun open(app: SessionApp, window: MemorySegment, onCommand: (MediaCommand) -> Unit): Transport {
            val controls = controlsOf(window)
            return builtOn(controls::close) {
                val timeline = WindowsRuntime.shaped(controls, TIMELINE_CONTROLS)
                builtOn(timeline::close) {
                    Transport(app = app, controls = controls, timeline = timeline, onCommand = onCommand)
                }
            }
        }

        private fun bit(isSet: Boolean): Int = 1.takeIf { isSet } ?: 0

        private fun ticksOf(duration: Duration): Long = duration.inWholeNanoseconds / TICK

        private fun controlsOf(window: MemorySegment): ComObject = Arena.ofConfined().use { arena ->
            WindowsRuntime.factory(name = CONTROLS_NAME, shape = INTEROP).use { factory ->
                factory.ask(GET_FOR_WINDOW, window, ComObject.idOf(arena, CONTROLS))
            }
        }

        private fun integerOf(event: ComObject): Int = Arena.ofConfined().use { arena ->
            val value = arena.allocate(ValueLayout.JAVA_INT)
            event.call(FIRST, value)
            value.get(ValueLayout.JAVA_INT, 0L)
        }

        private fun durationOf(event: ComObject): Duration = Arena.ofConfined().use { arena ->
            val value = arena.allocate(ValueLayout.JAVA_LONG)
            event.call(FIRST, value)
            val ticks = value.get(ValueLayout.JAVA_LONG, 0L)
            (ticks.coerceAtLeast(0) * TICK).nanoseconds
        }
    }
}
