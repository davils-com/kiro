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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class WasapiClient private constructor(private val client: ComObject, private val renderer: ComObject) {
    val size: Int = Endpoints.number { found -> client.call(BUFFER_SIZE, found) }

    val waiting: Int get() = Endpoints.number { found -> client.call(PADDING, found) }

    fun start() {
        client.call(START)
    }

    fun stop() {
        client.call(STOP)
    }

    fun reset() {
        client.call(RESET)
    }

    fun put(samples: FloatArray, start: Int, count: Int, frames: Int) {
        Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.ADDRESS)
            renderer.call(GET_BUFFER, frames, found)
            val data = found.get(ValueLayout.ADDRESS, 0L).reinterpret(count.toLong() * Float.SIZE_BYTES)
            MemorySegment.copy(samples, start, data, ValueLayout.JAVA_FLOAT, 0L, count)
            renderer.call(RELEASE_BUFFER, frames, 0)
        }
    }

    fun close() {
        renderer.close()
        client.close()
    }

    companion object {
        private const val CLIENT: String = "1CB9AD4C-DBFA-4C32-B178-C2F568A703B2"
        private const val RENDERER: String = "F294ACFC-3146-4483-A7BF-ADDCA7C260E2"
        private const val ACTIVATE: Int = 3
        private const val INITIALIZE: Int = 3
        private const val BUFFER_SIZE: Int = 4
        private const val PADDING: Int = 6
        private const val START: Int = 10
        private const val STOP: Int = 11
        private const val RESET: Int = 12
        private const val SERVICE: Int = 14
        private const val GET_BUFFER: Int = 3
        private const val RELEASE_BUFFER: Int = 4
        private const val EVERYWHERE: Int = 23
        private const val SHARED: Int = 0
        private const val CONVERTING: Int = 0x88000000.toInt()
        private const val LATENCY: Long = 2_000_000L
        private const val SHAPE_SIZE: Long = 20L
        private const val FRAME_SIZE: Long = 12L
        private const val BITS: Long = 14L
        private const val FLOATS: Short = 3

        fun open(endpoint: ComObject, format: AudioFormat): WasapiClient = Arena.ofConfined().use { arena ->
            val none = MemorySegment.NULL
            val client = endpoint.ask(ACTIVATE, ComObject.idOf(arena, CLIENT), EVERYWHERE, none)
            builtOn(client::close) {
                client.call(INITIALIZE, SHARED, CONVERTING, LATENCY, 0L, shapeOf(arena, format), none)
                val renderer = client.ask(SERVICE, ComObject.idOf(arena, RENDERER))
                builtOn(renderer::close) { WasapiClient(client = client, renderer = renderer) }
            }
        }

        private fun shapeOf(arena: Arena, format: AudioFormat): MemorySegment {
            val frameSize = format.channels * Float.SIZE_BYTES
            val shape = arena.allocate(SHAPE_SIZE, Int.SIZE_BYTES.toLong())
            shape.setAtIndex(ValueLayout.JAVA_SHORT, 0L, FLOATS)
            shape.setAtIndex(ValueLayout.JAVA_SHORT, 1L, format.channels.toShort())
            shape.setAtIndex(ValueLayout.JAVA_INT, 1L, format.sampleRate)
            shape.setAtIndex(ValueLayout.JAVA_INT, 2L, format.sampleRate * frameSize)
            shape.set(ValueLayout.JAVA_SHORT, FRAME_SIZE, frameSize.toShort())
            shape.set(ValueLayout.JAVA_SHORT, BITS, Float.SIZE_BITS.toShort())
            return shape
        }
    }
}
