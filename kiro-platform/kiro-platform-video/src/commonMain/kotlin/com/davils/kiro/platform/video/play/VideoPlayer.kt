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

package com.davils.kiro.platform.video.play

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.play.internal.SoundTrack
import com.davils.kiro.platform.video.play.internal.StageOpener
import com.davils.kiro.platform.video.play.internal.VideoEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration
import kotlin.time.TimeSource

/**
 * Plays videos. The sound sets the time and the pictures follow it; one that comes too late is left out. A video
 * without sound, or on a computer without a way to be heard, follows the clock of the system.
 *
 * Nothing here draws: the pictures come out of [frame], and `VideoSurface` of the media views shows them. In the
 * browser its own player decodes, so that of [SoundSettings] only the volume, the mute and the speed are heard there.
 *
 * All functions return at once and take effect in their order.
 *
 * @param output the way to the ear.
 * @param decoders what reads the pictures.
 * @param sounds what reads the sound.
 * @param context where the player works.
 * @param time the clock for videos without a sound.
 * @since 1.0.0
 */
public class VideoPlayer internal constructor(
    output: AudioOutput,
    decoders: VideoDecoders,
    sounds: AudioDecoders,
    context: CoroutineContext,
    time: TimeSource,
) : AutoCloseable {
    private val scope = CoroutineScope(context + SupervisorJob())
    private val currentSettings = MutableStateFlow(SoundSettings())
    private val opener = StageOpener(
        decoders = decoders,
        track = SoundTrack(output = output, decoders = sounds, context = context, time = time),
        scope = scope,
    )
    private val engine = VideoEngine(opener = opener, settings = currentSettings)

    init {
        engine.start(scope)
    }

    /**
     * What the player does.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<VideoState> get() = engine.state

    /**
     * The picture to show now, or `null` when there is none. It is released as soon as the next one takes its place, so
     * draw it at once or keep a copy.
     *
     * @since 1.0.0
     */
    public val frame: StateFlow<VideoFrame?> get() = engine.frame

    /**
     * How the player sounds and how fast it plays.
     *
     * @since 1.0.0
     */
    public val settings: StateFlow<SoundSettings> = currentSettings.asStateFlow()

    /**
     * Creates a player.
     *
     * @param output the way to the ear.
     * @param decoders what reads the pictures.
     * @param sounds what reads the sound.
     * @param context where the player works.
     * @since 1.0.0
     */
    public constructor(
        output: AudioOutput,
        decoders: VideoDecoders = VideoDecoders(),
        sounds: AudioDecoders = AudioDecoders(),
        context: CoroutineContext = Dispatchers.Default,
    ) : this(output = output, decoders = decoders, sounds = sounds, context = context, time = TimeSource.Monotonic)

    /**
     * Opens a video in place of the one before. It plays when the player was playing.
     *
     * @param source where the bytes come from, or `null` to leave the player empty.
     * @param position the place to start at.
     * @since 1.0.0
     */
    public fun load(source: MediaSource?, position: Duration = Duration.ZERO) {
        engine.load(source = source, position = position)
    }

    /**
     * Plays, from the start again when the video reached its end.
     *
     * @since 1.0.0
     */
    public fun play() {
        engine.send { play() }
    }

    /**
     * Holds the video.
     *
     * @since 1.0.0
     */
    public fun pause() {
        engine.send { pause() }
    }

    /**
     * Goes to a place in the video and shows its picture, also while the player holds. Of several places asked for in a
     * row, such as by a slider, only those are shown that the decoder keeps up with, and always the last one.
     *
     * @param position the place, kept within the video.
     * @since 1.0.0
     */
    public fun seek(position: Duration) {
        engine.goTo(position)
    }

    /**
     * Makes the pictures no larger than they are shown.
     *
     * @param bounds the space on the screen in pixels.
     * @since 1.0.0
     */
    public fun fit(bounds: VideoSize) {
        engine.send { fit(bounds) }
    }

    /**
     * Changes how the player sounds and how fast it plays.
     *
     * @param settings the settings.
     * @since 1.0.0
     */
    public fun adjust(settings: SoundSettings) {
        currentSettings.value = settings
        engine.send { adjust() }
    }

    /**
     * Waits until everything asked for so far has taken effect.
     *
     * @since 1.0.0
     */
    public suspend fun settle() {
        engine.settle()
    }

    /**
     * Stops the player for good and gives back what it holds.
     *
     * @since 1.0.0
     */
    override fun close() {
        scope.cancel()
    }
}
