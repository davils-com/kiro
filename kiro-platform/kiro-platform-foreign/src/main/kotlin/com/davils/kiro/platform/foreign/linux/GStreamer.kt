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

package com.davils.kiro.platform.foreign.linux

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

/**
 * The functions of GStreamer 1.0 for pipelines that begin with an `appsrc` and end with an `appsink`.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object GStreamer {
    private const val PIECE: Long = 65_536L
    private const val LARGEST: Long = 1L shl 24
    private const val CALLBACKS: Long = 8L
    private const val RANDOM_ACCESS: Int = 2

    private val core: SymbolLookup by lazy { Foreign.library("libgstreamer-1.0.so.0") }
    private val app: SymbolLookup by lazy { Foreign.library("libgstapp-1.0.so.0") }
    private val pointer = ValueLayout.ADDRESS

    /**
     * Whether GStreamer is installed and could be started.
     *
     * @since 1.0.0
     */
    public val isReady: Boolean by lazy {
        val none = MemorySegment.NULL
        val started = isolated { integer("gst_init_check", none, none, none) != 0 }
        started.getOrDefault(false)
    }

    private val callbacks: MemorySegment by lazy {
        val need = Foreign.callback(listOf(pointer, ValueLayout.JAVA_INT, pointer)) { arguments ->
            val size = (arguments[1] as? Int ?: 0).toLong().takeIf { count -> count in 1L..LARGEST } ?: PIECE
            give(source = segmentOf(arguments[0]), place = SourcePlace.of(segmentOf(arguments[2])), size = size)
            null
        }
        val enough = Foreign.callback(listOf(pointer, pointer)) { null }
        val seek = Foreign.callback(
            parameters = listOf(pointer, ValueLayout.JAVA_LONG, pointer),
            result = ValueLayout.JAVA_INT,
        ) { arguments ->
            SourcePlace.of(segmentOf(arguments[2]))?.move(arguments[1] as? Long ?: 0L)
            1
        }
        val table = Arena.global().allocate(pointer, CALLBACKS)
        listOf(need, enough, seek).forEachIndexed { index, call -> table.setAtIndex(pointer, index.toLong(), call) }
        table
    }

    private fun give(source: MemorySegment, place: SourcePlace?, size: Long) {
        var isGiven = false
        try {
            isGiven = place != null && isGiven(source = source, place = place, size = size)
        } finally {
            if (!isGiven) end(source)
        }
    }

    private fun isGiven(source: MemorySegment, place: SourcePlace, size: Long): Boolean =
        Arena.ofConfined().use { arena ->
            val data = arena.allocate(size)
            place.give(data) { count -> push(source = source, data = data, size = count.toLong()) }
        }

    private fun end(source: MemorySegment) {
        val _ = integer("gst_app_src_end_of_stream", source)
    }

    private fun push(source: MemorySegment, data: MemorySegment, size: Long): Boolean {
        val none = MemorySegment.NULL
        val buffer = pointer("gst_buffer_new_allocate", none, size, none)
        check(buffer.address() != 0L) { "GStreamer has no room for the bytes" }
        val _ = long("gst_buffer_fill", buffer, 0L, data, size)
        return integer("gst_app_src_push_buffer", source, buffer) == 0
    }

    private fun segmentOf(argument: Any?): MemorySegment = argument as? MemorySegment ?: MemorySegment.NULL

    /**
     * Lets an `appsrc` read bytes at any position. The element is released.
     *
     * @param element the `appsrc`.
     * @param bytes the bytes, to be passed to [forget] after the pipeline.
     * @since 1.0.0
     */
    public fun feed(element: MemorySegment, bytes: NativeBytes) {
        val _ = SourcePlace(bytes)
        run("gst_app_src_set_stream_type", element, RANDOM_ACCESS)
        run("gst_app_src_set_size", element, bytes.size)
        run("gst_app_src_set_callbacks", element, callbacks, bytes.handle, MemorySegment.NULL)
        run("gst_object_unref", element)
    }

    /**
     * Forgets how far bytes were read once their pipeline is gone.
     *
     * @param bytes the bytes.
     * @since 1.0.0
     */
    public fun forget(bytes: NativeBytes) {
        SourcePlace.of(bytes.handle)?.close()
    }

    /**
     * Calls a function that returns an integer of 32 bits.
     *
     * @param function the name of the function.
     * @param arguments its arguments.
     * @return the result.
     * @throws NoSuchElementException if this GStreamer has no such function.
     * @since 1.0.0
     */
    public fun integer(function: String, vararg arguments: Any): Int =
        Foreign.integer(symbol(function), arguments.asList())

    /**
     * Calls a function that returns an integer of 64 bits.
     *
     * @param function the name of the function.
     * @param arguments its arguments.
     * @return the result.
     * @throws NoSuchElementException if this GStreamer has no such function.
     * @since 1.0.0
     */
    public fun long(function: String, vararg arguments: Any): Long = Foreign.long(symbol(function), arguments.asList())

    /**
     * Calls a function that returns a pointer.
     *
     * @param function the name of the function.
     * @param arguments its arguments.
     * @return the result.
     * @throws NoSuchElementException if this GStreamer has no such function.
     * @since 1.0.0
     */
    public fun pointer(function: String, vararg arguments: Any): MemorySegment =
        Foreign.pointer(symbol(function), arguments.asList())

    /**
     * Calls a function without a result.
     *
     * @param function the name of the function.
     * @param arguments its arguments.
     * @throws NoSuchElementException if this GStreamer has no such function.
     * @since 1.0.0
     */
    public fun run(function: String, vararg arguments: Any) {
        Foreign.run(symbol(function), arguments.asList())
    }

    private fun symbol(name: String): MemorySegment {
        val found = core.find(name).or { app.find(name) }
        return found.orElseThrow()
    }
}
