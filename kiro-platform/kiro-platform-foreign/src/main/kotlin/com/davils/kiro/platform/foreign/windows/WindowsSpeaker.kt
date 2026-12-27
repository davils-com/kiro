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
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Plays samples through a device in the shared mode of WASAPI, which converts them to what the device wants.
 *
 * A speaker is opened stopped. Windows wants it released by the thread that opened it, so each one keeps a thread for
 * these two steps; every other function runs on the thread of the caller.
 *
 * @param endpoint the identifier of the device, or `null` for the one Windows plays through.
 * @param rate how many samples a channel has in a second.
 * @param channels how many channels there are.
 * @param places where the channels are heard, a bit of `SPEAKER_FRONT_LEFT` and the others for each of them.
 * @throws IllegalStateException if Windows cannot open the device.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class WindowsSpeaker(endpoint: String?, rate: Int, channels: Int, places: Int) {
    init {
        NativeLibrary.checkPresent()
    }

    private val keeper: ExecutorService = Executors.newSingleThreadExecutor { task ->
        Thread(task, "kiro-speaker").apply { isDaemon = true }
    }

    private val isClosed: AtomicBoolean = AtomicBoolean(false)

    private val speaker: Long = builtOn(keeper::shutdown) {
        kept { SpeakerLibrary.open(endpoint = endpoint, rate = rate, channels = channels, places = places) }
    }

    /**
     * How many samples of each channel fit into the buffer.
     *
     * @since 1.0.0
     */
    public val size: Int = builtOn(::close) { SpeakerLibrary.size(speaker) }

    /**
     * How many samples of each channel wait in the buffer to be heard.
     *
     * @since 1.0.0
     */
    public val waiting: Int get() = SpeakerLibrary.waiting(speaker)

    /**
     * Puts samples into the buffer, which must have room for them.
     *
     * @param samples the samples, one of each channel after the other.
     * @param start the index of the first one.
     * @param count how many samples of all channels together are put.
     * @throws IllegalStateException if the buffer has no room or the device is gone.
     * @since 1.0.0
     */
    public fun put(samples: FloatArray, start: Int, count: Int) {
        SpeakerLibrary.put(speaker = speaker, samples = samples, start = start, count = count)
    }

    /**
     * Plays what is in the buffer.
     *
     * @throws IllegalStateException if the device is gone or plays already.
     * @since 1.0.0
     */
    public fun start() {
        SpeakerLibrary.start(speaker)
    }

    /**
     * Stops and keeps what is in the buffer.
     *
     * @throws IllegalStateException if the device is gone.
     * @since 1.0.0
     */
    public fun stop() {
        SpeakerLibrary.stop(speaker)
    }

    /**
     * Empties the buffer of a stopped speaker.
     *
     * @throws IllegalStateException if the device is gone or still plays.
     * @since 1.0.0
     */
    public fun reset() {
        SpeakerLibrary.reset(speaker)
    }

    /**
     * Gives the device back and waits until that is done.
     *
     * @since 1.0.0
     */
    public fun close() {
        if (!isClosed.compareAndSet(false, true)) return
        kept { SpeakerLibrary.close(speaker) }
        keeper.shutdown()
    }

    private fun <T> kept(step: () -> T): T {
        val running = CompletableFuture.supplyAsync({ runCatching(step) }, keeper)
        return running.join().getOrThrow()
    }

    /**
     * Knows the devices.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Lists the devices that can be heard now.
         *
         * @return their names by their identifiers. A name is empty when Windows does not tell it.
         * @throws IllegalStateException if Windows does not list them.
         * @since 1.0.0
         */
        public fun endpoints(): Map<String, String> {
            NativeLibrary.checkPresent()
            val parts = SpeakerLibrary.endpoints().toList()
            return parts.chunked(2).associate { [id, name] -> id to name }
        }

        /**
         * Asks which device Windows plays through.
         *
         * @return its identifier, or `null` when there is no device.
         * @throws IllegalStateException if Windows does not tell it.
         * @since 1.0.0
         */
        public fun usualEndpoint(): String? {
            NativeLibrary.checkPresent()
            return SpeakerLibrary.usualEndpoint()
        }
    }
}
