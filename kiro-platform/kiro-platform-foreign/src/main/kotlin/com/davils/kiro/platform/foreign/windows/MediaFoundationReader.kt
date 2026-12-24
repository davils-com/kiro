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

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

/**
 * Reads one stream of a file, its first sound or its first video, with the codecs of Windows.
 *
 * @param stream the stream, `-3` for the first sound and `-4` for the first video.
 * @param bytes what the reader reads. They are closed with it.
 * @param type the media type of the bytes, or `null` to let Windows find it.
 * @param options the attributes of the reader that are switched on, by their identifiers.
 * @throws IllegalStateException if Windows cannot read them.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class MediaFoundationReader(
    private val stream: Int,
    private val bytes: NativeBytes,
    type: String?,
    options: List<String> = emptyList(),
) {
    private val reader = MediaFoundation.reader(bytes = bytes, type = type, options = options)

    /**
     * Whether the last sample was taken.
     *
     * @since 1.0.0
     */
    public var isOver: Boolean = false
        private set

    init {
        val chosen = isolated {
            reader.call(SELECT, EVERY, 0)
            reader.call(SELECT, stream, 1)
        }
        if (chosen.isFailure) reader.close()
        chosen.getOrThrow()
    }

    /**
     * Asks for samples of a format.
     *
     * @param values the values of the format by their identifiers.
     * @throws IllegalStateException if Windows cannot give this format.
     * @since 1.0.0
     */
    public fun choose(values: Map<String, Any>) {
        MediaFoundation.mediaType().use { type ->
            MediaFoundation.describe(owner = type, values = values)
            reader.call(SET_TYPE, stream, MemorySegment.NULL, type.address)
        }
    }

    /**
     * Reads the format of the stream in the file.
     *
     * @param T the type of what the block returns.
     * @param block receives the format.
     * @return what the block returned.
     * @since 1.0.0
     */
    public fun <T> native(block: (ComObject) -> T): T = reader.ask(NATIVE_TYPE, stream, 0).use(block)

    /**
     * Reads the format of the samples.
     *
     * @param T the type of what the block returns.
     * @param block receives the format.
     * @return what the block returned.
     * @since 1.0.0
     */
    public fun <T> current(block: (ComObject) -> T): T = reader.ask(CURRENT_TYPE, stream).use(block)

    /**
     * Asks how long the media lasts.
     *
     * @return the length, or `null` when nothing tells it.
     * @since 1.0.0
     */
    public fun length(): Duration? = Arena.ofConfined().use { arena ->
        val value = arena.allocate(VARIANT_SIZE, Long.SIZE_BYTES.toLong())
        val asked = isolated { reader.call(PRESENTATION, SOURCE, ComObject.idOf(arena, LENGTH), value) }
        timeOf(value.get(ValueLayout.JAVA_LONG, Long.SIZE_BYTES.toLong())).takeIf { asked.isSuccess }
    }

    /**
     * Goes to the last place at or before a position from which the media can be decoded.
     *
     * @param position the position.
     * @throws IllegalStateException if the reader cannot go there.
     * @since 1.0.0
     */
    public fun seek(position: Duration) {
        Arena.ofConfined().use { arena ->
            val value = arena.allocate(VARIANT_SIZE, Long.SIZE_BYTES.toLong())
            value.set(ValueLayout.JAVA_SHORT, 0L, LONG)
            value.set(ValueLayout.JAVA_LONG, Long.SIZE_BYTES.toLong(), position.inWholeNanoseconds / TICK)
            reader.call(MOVE, ComObject.idOf(arena, NOTHING), value)
        }
        isOver = false
    }

    /**
     * Reads the next sample.
     *
     * @param T the type of what the block returns.
     * @param block receives the sample, which is only valid within it, and its time.
     * @return what the block returned, or `null` when this step gave no sample.
     * @throws IllegalStateException if the reader failed.
     * @since 1.0.0
     */
    public fun <T : Any> take(block: (ComObject, Duration) -> T?): T? = Arena.ofConfined().use { arena ->
        val flags = arena.allocate(ValueLayout.JAVA_INT)
        val time = arena.allocate(ValueLayout.JAVA_LONG)
        val found = arena.allocate(ValueLayout.ADDRESS)
        reader.call(READ, stream, 0, MemorySegment.NULL, flags, time, found)
        val told = flags.get(ValueLayout.JAVA_INT, 0L)
        isOver = told and OVER != 0
        val sample = found.get(ValueLayout.ADDRESS, 0L).takeIf { address -> address.address() != 0L }
        val taken = sample?.let { address ->
            ComObject.of(address).use { owner -> block(owner, timeOf(time.get(ValueLayout.JAVA_LONG, 0L))) }
        }
        check(told and BROKEN == 0) { "Media Foundation cannot read the media" }
        taken
    }

    /**
     * Releases the reader and forgets its bytes.
     *
     * @since 1.0.0
     */
    public fun close() {
        bytes.close()
        reader.close()
    }

    /**
     * Reads samples.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val SOURCE: Int = -1
        private const val EVERY: Int = -2
        private const val SELECT: Int = 4
        private const val NATIVE_TYPE: Int = 5
        private const val CURRENT_TYPE: Int = 6
        private const val SET_TYPE: Int = 7
        private const val MOVE: Int = 8
        private const val READ: Int = 9
        private const val PRESENTATION: Int = 12
        private const val DURATION: Int = 37
        private const val WHOLE: Int = 41
        private const val LOCK: Int = 3
        private const val UNLOCK: Int = 4
        private const val OVER: Int = 2
        private const val BROKEN: Int = 1
        private const val VARIANT_SIZE: Long = 24L
        private const val LONG: Short = 20
        private const val TICK: Long = 100L
        private const val NOTHING: String = "00000000-0000-0000-0000-000000000000"
        private const val LENGTH: String = "6C990D33-BB8E-477A-8598-0D5D96FCD88A"

        private fun timeOf(ticks: Long): Duration = (ticks * TICK).nanoseconds

        /**
         * Reads how long a sample lasts.
         *
         * @param sample the sample.
         * @return the time, or `null` when the sample does not tell it.
         * @since 1.0.0
         */
        public fun durationOf(sample: ComObject): Duration? = Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.JAVA_LONG)
            val asked = isolated { sample.call(DURATION, found) }
            timeOf(found.get(ValueLayout.JAVA_LONG, 0L)).takeIf { asked.isSuccess }
        }

        /**
         * Lends the content of a sample in one piece.
         *
         * @param T the type of what the block returns.
         * @param sample the sample.
         * @param block receives the memory, which is only valid within it.
         * @return what the block returned.
         * @since 1.0.0
         */
        public fun <T> content(sample: ComObject, block: (MemorySegment) -> T): T = sample.ask(WHOLE).use { buffer ->
            Arena.ofConfined().use { arena ->
                val data = arena.allocate(ValueLayout.ADDRESS)
                val size = arena.allocate(ValueLayout.JAVA_INT)
                buffer.call(LOCK, data, MemorySegment.NULL, size)
                val length = size.get(ValueLayout.JAVA_INT, 0L).toLong()
                try {
                    block(data.get(ValueLayout.ADDRESS, 0L).reinterpret(length))
                } finally {
                    buffer.call(UNLOCK)
                }
            }
        }
    }
}
