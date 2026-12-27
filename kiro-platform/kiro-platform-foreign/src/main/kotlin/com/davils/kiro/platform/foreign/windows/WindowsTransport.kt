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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import kotlin.time.Duration

/**
 * The media controls Windows shows for a window: the buttons, what is played and its timeline. Nothing is shown before
 * [enable].
 *
 * @param window the window, `HWND`. Windows wants the controls opened on its thread.
 * @param app the name of the application.
 * @param listener hears the buttons and the timeline until [close].
 * @throws IllegalStateException if Windows has no controls for the window.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class WindowsTransport(window: MemorySegment, app: String, listener: WindowsTransportListener) {
    init {
        NativeLibrary.checkPresent()
    }

    private val transport: Long =
        TransportLibrary.open(window = window.address(), app = app, listener = TransportCalls(listener))

    /**
     * Shows the controls with their buttons.
     *
     * @param isPlaying whether something is heard, and not paused.
     * @param hasNext whether something follows.
     * @param hasPrevious whether something came before.
     * @param speed how fast it is played, `1.0` for the usual speed.
     * @throws IllegalStateException if Windows refuses.
     * @since 1.0.0
     */
    public fun enable(isPlaying: Boolean, hasNext: Boolean, hasPrevious: Boolean, speed: Double) {
        TransportLibrary.enable(
            transport = transport,
            isPlaying = isPlaying,
            hasNext = hasNext,
            hasPrevious = hasPrevious,
            speed = speed,
        )
    }

    /**
     * Shows what is played.
     *
     * @param title the title.
     * @param artist who plays it, or an empty text.
     * @param album the album, or an empty text.
     * @param cover the bytes of a picture in a format Windows knows, or `null` for none.
     * @throws IllegalStateException if Windows refuses.
     * @since 1.0.0
     */
    public fun describe(title: String, artist: String, album: String, cover: ByteArray?) {
        TransportLibrary.describe(transport = transport, title = title, artist = artist, album = album, cover = cover)
    }

    /**
     * Shows the timeline, which goes on by itself while something is played.
     *
     * @param length how long it lasts, or zero for no timeline.
     * @param position where it is now.
     * @throws IllegalStateException if Windows refuses.
     * @since 1.0.0
     */
    public fun place(length: Duration, position: Duration) {
        TransportLibrary.place(
            transport = transport,
            length = WindowsTime.ticksOf(length),
            position = WindowsTime.ticksOf(position),
        )
    }

    /**
     * Empties the controls and hides them.
     *
     * @throws IllegalStateException if Windows refuses.
     * @since 1.0.0
     */
    public fun clear() {
        TransportLibrary.clear(transport)
    }

    /**
     * Hides the controls for good. The listener hears nothing any more.
     *
     * @since 1.0.0
     */
    public fun close() {
        TransportLibrary.close(transport)
    }
}
