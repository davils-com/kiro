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

package com.davils.kiro.platform.audio.play

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.play.internal.PlayerEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration

/**
 * Plays a queue of sounds without a gap between them.
 *
 * Every function returns at once and is done in its turn. [state] tells what came of it. The functions may be called
 * from any thread.
 *
 * @param output the way to the ear.
 * @param decoders opens the sounds.
 * @param context where the player works.
 * @since 1.0.0
 */
public class AudioPlayer(
    output: AudioOutput,
    decoders: AudioDecoders = AudioDecoders(),
    context: CoroutineContext = Dispatchers.Default,
) : AutoCloseable {
    private val scope = CoroutineScope(context + SupervisorJob())
    private val currentSettings = MutableStateFlow(SoundSettings())
    private val engine = PlayerEngine(output = output, decoders = decoders, settings = currentSettings)

    init {
        engine.start(scope)
    }

    /**
     * Where the player is.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<PlayerState> get() = engine.state

    /**
     * How the player sounds.
     *
     * @since 1.0.0
     */
    public val settings: StateFlow<SoundSettings> = currentSettings.asStateFlow()

    /**
     * Replaces the queue and goes to one of its sounds. The player goes on playing or holding, as before.
     *
     * @param items the sounds in their order.
     * @param index the sound to go to.
     * @param position how far into the sound.
     * @throws IllegalArgumentException if there is no sound at [index] of a queue that is not empty.
     * @since 1.0.0
     */
    public fun load(items: List<PlayerItem>, index: Int = 0, position: Duration = Duration.ZERO) {
        require(items.isEmpty() || index in items.indices) { "No sound lies at $index of ${items.size}" }
        engine.send { load(items = items, index = index, position = position) }
    }

    /**
     * Replaces the queue around the sound that is heard, which goes on. A queue without it is loaded from its start.
     *
     * @param items the sounds in their order.
     * @since 1.0.0
     */
    public fun arrange(items: List<PlayerItem>) {
        engine.send { arrange(items) }
    }

    /**
     * Plays. After the end the queue starts over, and after a failure the player tries again.
     *
     * @since 1.0.0
     */
    public fun play() {
        engine.send { play() }
    }

    /**
     * Holds at once.
     *
     * @since 1.0.0
     */
    public fun pause() {
        engine.send { pause() }
    }

    /**
     * Goes to a place in the sound that is heard.
     *
     * @param position the place. One before the start or behind the end becomes the start or the end.
     * @since 1.0.0
     */
    public fun seek(position: Duration) {
        engine.send { seek(position) }
    }

    /**
     * Goes to a sound of the queue. Nothing happens when there is none at [index].
     *
     * @param index the place in the queue.
     * @since 1.0.0
     */
    public fun select(index: Int) {
        engine.send { select(index) }
    }

    /**
     * Goes to the next sound, or to the first after the last when the player repeats its queue.
     *
     * @since 1.0.0
     */
    public fun next() {
        engine.send { skip(1) }
    }

    /**
     * Goes to the sound before.
     *
     * @since 1.0.0
     */
    public fun previous() {
        engine.send { skip(-1) }
    }

    /**
     * Changes what happens at the end of a sound.
     *
     * @param repetition what happens.
     * @since 1.0.0
     */
    public fun repeat(repetition: Repetition) {
        engine.send { repeat(repetition) }
    }

    /**
     * Changes how the player sounds. It is heard within a fraction of a second.
     *
     * @param settings how it sounds.
     * @since 1.0.0
     */
    public fun adjust(settings: SoundSettings) {
        currentSettings.value = settings
    }

    /**
     * Plays through another device from now on.
     *
     * @param device the device, or `null` for the default of the operating system.
     * @since 1.0.0
     */
    public fun use(device: AudioDevice?) {
        engine.send { use(device) }
    }

    /**
     * Returns the sound that was heard last, for a visualizer.
     *
     * @param frames the most frames to return.
     * @return the sound that ends now, or `null` before anything was heard.
     * @throws IllegalArgumentException if [frames] is not positive.
     * @since 1.0.0
     */
    public fun heard(frames: Int): AudioBlock? {
        require(frames > 0) { "Nobody hears $frames frames" }
        return engine.heard(frames)
    }

    /**
     * Waits until everything the player was asked for so far is done, so that [state] tells what came of it. A closed
     * player does not keep anyone waiting.
     *
     * @since 1.0.0
     */
    public suspend fun settle() {
        engine.settle()
    }

    override fun close() {
        scope.cancel()
    }
}
