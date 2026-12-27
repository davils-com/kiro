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

package com.davils.kiro.platform.audio.output.internal.linux

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.delay
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class PulseLine private constructor(
    override val format: AudioFormat,
    private val session: PulseSession,
    device: String?,
) : AudioLine {
    private val frameSize = format.channels * Float.SIZE_BYTES
    private val stream: MemorySegment
    private var target = 0L

    @Volatile
    private var written = 0L

    @Volatile
    private var emptySince: TimeMark? = null

    init {
        stream = builtOn(session::close) {
            Arena.ofConfined().use { arena -> session.locked { connected(arena, device) } }
        }
    }

    override val played: Long
        get() {
            val _ = room()
            val waiting = (latency() - (emptySince?.elapsedNow() ?: Duration.ZERO)).coerceAtLeast(Duration.ZERO)
            val frames = (waiting.toDouble(DurationUnit.SECONDS) * format.sampleRate).toLong()
            return (written - frames).coerceAtLeast(0L)
        }

    private fun connected(arena: Arena, device: String?): MemorySegment {
        val shape = arena.allocateFrom(ValueLayout.JAVA_INT, FLOATS, format.sampleRate, format.channels)
        val size = format.sampleRate / PARTS * frameSize
        val sizes = arena.allocateFrom(ValueLayout.JAVA_INT, -1, size, frameSize, -1, -1)
        val none = MemorySegment.NULL
        val stream = Pulse.pointer("pa_stream_new", session.context, arena.allocateFrom("sound"), shape, none)
        check(stream.address() != 0L) { "The sound server takes no such sound" }
        builtOn({ Pulse.run("pa_stream_unref", stream) }) {
            val name = device?.let(arena::allocateFrom) ?: none
            val flags = FLAGS.takeIf { device == null } ?: (FLAGS or STAYING)
            val status = Pulse.integer("pa_stream_connect_playback", stream, name, sizes, flags, none, none)
            check(status == 0) { "The sound server refused with $status" }
        }
        return stream
    }

    private fun measure() {
        target = session.locked {
            val sizes = Pulse.pointer("pa_stream_get_buffer_attr", stream).reinterpret(SIZES)
            Integer.toUnsignedLong(sizes.get(ValueLayout.JAVA_INT, Int.SIZE_BYTES.toLong()))
        }
    }

    private fun latency(): Duration = Arena.ofConfined().use { arena ->
        val time = arena.allocate(ValueLayout.JAVA_LONG)
        val isNegative = arena.allocate(ValueLayout.JAVA_INT)
        val status = session.locked { Pulse.integer("pa_stream_get_latency", stream, time, isNegative) }
        val isKnown = status == 0 && isNegative.get(ValueLayout.JAVA_INT, 0L) == 0
        time.get(ValueLayout.JAVA_LONG, 0L).microseconds.takeIf { isKnown } ?: Duration.ZERO
    }

    private fun room(): Long {
        val room = session.locked { Pulse.long("pa_stream_writable_size", stream) }
        check(room >= 0L) { "The device was taken away" }
        if (room < target) emptySince = null
        if (room >= target && emptySince == null) emptySince = TimeSource.Monotonic.markNow()
        return room
    }

    override suspend fun write(samples: FloatArray) {
        var done = 0
        while (done < samples.size) {
            val frames = minOf(a = room() / frameSize, b = (samples.size - done).toLong() / format.channels).toInt()
            if (frames == 0) delay(WAIT)
            if (frames > 0) push(samples = samples, start = done, size = frames * format.channels)
            done += frames * format.channels
        }
    }

    private fun push(samples: FloatArray, start: Int, size: Int) {
        val bytes = size.toLong() * Float.SIZE_BYTES
        Arena.ofConfined().use { arena ->
            val data = arena.allocate(bytes, Float.SIZE_BYTES.toLong())
            MemorySegment.copy(samples, start, data, ValueLayout.JAVA_FLOAT, 0L, size)
            session.locked {
                val status = Pulse.integer("pa_stream_write", stream, data, bytes, MemorySegment.NULL, 0L, 0)
                check(status == 0) { "The sound server refused with $status" }
            }
        }
        emptySince = null
        written += size / format.channels
    }

    override fun pause() {
        cork(1)
    }

    override fun resume() {
        cork(0)
    }

    private fun cork(value: Int) {
        val none = MemorySegment.NULL
        session.locked { session.forget(Pulse.pointer("pa_stream_cork", stream, value, none, none)) }
    }

    override fun flush() {
        val none = MemorySegment.NULL
        session.locked { session.forget(Pulse.pointer("pa_stream_flush", stream, none, none)) }
        written = 0L
        emptySince = null
    }

    override fun close() {
        session.locked {
            val _ = Pulse.integer("pa_stream_disconnect", stream)
            Pulse.run("pa_stream_unref", stream)
        }
        session.close()
    }

    companion object {
        private const val READY: Int = 2
        private const val SIZES: Long = 20L
        private const val FLOATS: Int = 5
        private const val PARTS: Int = 5
        private const val FLAGS: Int = 0x200A
        private const val STAYING: Int = 0x200
        private val WAIT: Duration = 5.milliseconds

        suspend fun open(format: AudioFormat, device: String?): PulseLine {
            val session = PulseSession.open()
            val line = PulseLine(format = format, session = session, device = device)
            builtOn(line::close) {
                session.awaitState(READY) { Pulse.integer("pa_stream_get_state", line.stream) }
                line.measure()
            }
            return line
        }
    }
}
