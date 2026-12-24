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

package com.davils.kiro.platform.audio.output.internal.macos

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.internal.FrameClock
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.channels.Channel
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.Volatile

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class QueueLine(override val format: AudioFormat, device: String?) : AudioLine {
    private val id = ids.incrementAndGet()
    private val clock = FrameClock(sampleRate = format.sampleRate, largest = FRAMES)
    private val free = Channel<MemorySegment>(BUFFERS)
    private val rounds = ConcurrentHashMap<Long, Long>()
    private val queue: MemorySegment

    @Volatile
    private var round = 0L

    override val played: Long get() = clock.played

    init {
        lines[id] = this
        queue = builtOn({ lines.remove(id) }) {
            Arena.ofConfined().use { arena -> opened(arena = arena, device = device) }
        }
    }

    private fun opened(arena: Arena, device: String?): MemorySegment {
        val found = arena.allocate(ValueLayout.ADDRESS)
        val none = MemorySegment.NULL
        val user = MemorySegment.ofAddress(id)
        CoreAudio.queue("AudioQueueNewOutput", shapeOf(arena), callback, user, none, none, 0, found)
        val queue = found.get(ValueLayout.ADDRESS, 0L)
        builtOn({ dispose(queue) }) {
            device?.let { uid -> choose(arena = arena, queue = queue, device = uid) }
            repeat(BUFFERS) {
                CoreAudio.queue("AudioQueueAllocateBuffer", queue, FRAMES * format.channels * Float.SIZE_BYTES, found)
                val _ = free.trySend(found.get(ValueLayout.ADDRESS, 0L).reinterpret(BUFFER_SIZE))
            }
            CoreAudio.queue("AudioQueueStart", queue, none)
        }
        return queue
    }

    private fun dispose(queue: MemorySegment) {
        CoreAudio.queue("AudioQueueDispose", queue, 1.toByte())
    }

    private fun shapeOf(arena: Arena): MemorySegment {
        val frameSize = format.channels * Float.SIZE_BYTES
        val shape = arena.allocate(SHAPE_SIZE, Long.SIZE_BYTES.toLong())
        shape.set(ValueLayout.JAVA_DOUBLE, 0L, format.sampleRate.toDouble())
        val code = CoreAudio.codeOf("lpcm")
        val rest = listOf(code, PACKED_FLOATS, frameSize, 1, frameSize, format.channels, Float.SIZE_BITS)
        rest.forEachIndexed { index, value -> shape.set(ValueLayout.JAVA_INT, SHAPE_REST + index * INT, value) }
        return shape
    }

    private fun choose(arena: Arena, queue: MemorySegment, device: String) {
        val name = CoreFoundation.string(device)
        val value = arena.allocateFrom(ValueLayout.ADDRESS, name)
        try {
            CoreAudio.queue("AudioQueueSetProperty", queue, CoreAudio.codeOf("aqcd"), value, Long.SIZE_BYTES)
        } finally {
            CoreFoundation.release(name)
        }
    }

    override suspend fun write(samples: FloatArray) {
        val size = FRAMES * format.channels
        for (start in samples.indices step size) {
            val buffer = free.receive()
            val count = minOf(a = size, b = samples.size - start)
            val bytes = count * Float.SIZE_BYTES
            val data = buffer.get(ValueLayout.ADDRESS, DATA).reinterpret(bytes.toLong())
            MemorySegment.copy(samples, start, data, ValueLayout.JAVA_FLOAT, 0L, count)
            buffer.set(ValueLayout.JAVA_INT, DATA_SIZE, bytes)
            rounds[buffer.address()] = round
            CoreAudio.queue("AudioQueueEnqueueBuffer", queue, buffer, 0, MemorySegment.NULL)
        }
    }

    private fun played(buffer: MemorySegment) {
        val open = buffer.reinterpret(BUFFER_SIZE)
        val frames = open.get(ValueLayout.JAVA_INT, DATA_SIZE) / (format.channels * Float.SIZE_BYTES)
        if (rounds.remove(buffer.address()) == round) clock.complete(frames)
        val _ = free.trySend(open)
    }

    override fun pause() {
        CoreAudio.queue("AudioQueuePause", queue)
        clock.pause()
    }

    override fun resume() {
        CoreAudio.queue("AudioQueueStart", queue, MemorySegment.NULL)
        clock.resume()
    }

    override fun flush() {
        round++
        CoreAudio.queue("AudioQueueReset", queue)
        clock.reset()
    }

    override fun close() {
        if (lines.remove(id) != null) dispose(queue)
        val _ = free.close()
    }

    private companion object {
        const val BUFFERS: Int = 10
        const val FRAMES: Int = 1_024
        const val PACKED_FLOATS: Int = 9
        const val SHAPE_SIZE: Long = 40L
        const val SHAPE_REST: Long = 8L
        const val INT: Long = 4L
        const val BUFFER_SIZE: Long = 56L
        const val DATA: Long = 8L
        const val DATA_SIZE: Long = 16L
        val ids: AtomicLong = AtomicLong()
        val lines: MutableMap<Long, QueueLine> = ConcurrentHashMap()

        val callback: MemorySegment by lazy {
            Foreign.callback(listOf(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS)) { arguments ->
                val [user, _, buffer] = arguments.map { argument -> argument as? MemorySegment ?: MemorySegment.NULL }
                lines[user.address()]?.played(buffer)
                null
            }
        }
    }
}
