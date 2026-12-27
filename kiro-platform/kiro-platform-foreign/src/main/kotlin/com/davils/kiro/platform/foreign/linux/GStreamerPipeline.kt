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
import java.lang.foreign.ValueLayout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

/**
 * A pipeline of GStreamer that reads from an `appsrc` named `in` and ends in an `appsink` named `out`.
 *
 * @param script the pipeline as `gst-launch-1.0` takes it.
 * @param bytes what the pipeline reads. They are closed with it.
 * @throws IllegalStateException if this GStreamer lacks an element of the pipeline. The bytes stay open.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class GStreamerPipeline(script: String, private val bytes: NativeBytes) {
    private val pipeline = launched(script)
    private val sink = elementOf("out")
    private var isBroken = false
    private var codec: String? = null

    /**
     * Whether the last sample was taken.
     *
     * @since 1.0.0
     */
    public val isOver: Boolean get() = GStreamer.integer("gst_app_sink_is_eos", sink) != 0

    /**
     * Whether the pipeline failed because this GStreamer has nothing that reads such media, instead of because the
     * media are damaged.
     *
     * @since 1.0.0
     */
    public var isUnknown: Boolean = false
        private set

    init {
        val fed = isolated { GStreamer.feed(element = elementOf("in"), bytes = bytes) }
        if (fed.isFailure) drop()
        fed.getOrThrow()
    }

    private fun elementOf(name: String): MemorySegment = Arena.ofConfined().use { arena ->
        GStreamer.pointer("gst_bin_get_by_name", pipeline, arena.allocateFrom(name))
    }

    /**
     * Lets the pipeline run.
     *
     * @since 1.0.0
     */
    public fun start() {
        val _ = GStreamer.integer(CHANGE, pipeline, PLAYING)
    }

    /**
     * Waits up to a tenth of a second for the next sample.
     *
     * @param T the type of what the block returns.
     * @param block receives the sample, which is only valid within it.
     * @return what the block returned, or `null` when no sample has come yet or [isOver].
     * @throws IllegalStateException if the pipeline failed.
     * @since 1.0.0
     */
    public fun <T : Any> take(block: (MemorySegment) -> T): T? {
        val sample = GStreamer.pointer("gst_app_sink_try_pull_sample", sink, PATIENCE)
        val isMissing = sample.address() == 0L
        if (isMissing) listen()
        check(!isMissing || !isBroken) { "GStreamer cannot read the media" }
        if (isMissing) return null
        try {
            return block(sample)
        } finally {
            GStreamer.run(DROP, sample)
        }
    }

    private fun listen() {
        val bus = GStreamer.pointer("gst_element_get_bus", pipeline)
        val messages = generateSequence { messageOf(bus) }
        messages.take(MESSAGES).forEach(::hear)
        GStreamer.run(FORGET, bus)
    }

    private fun messageOf(bus: MemorySegment): MemorySegment? {
        val message = GStreamer.pointer("gst_bus_pop_filtered", bus, ERROR or TAG)
        return message.takeUnless { found -> found.address() == 0L }
    }

    private fun hear(message: MemorySegment) {
        try {
            val kind = message.reinterpret(KIND_PLACE + Int.SIZE_BYTES).get(ValueLayout.JAVA_INT, KIND_PLACE)
            isBroken = isBroken || kind == ERROR
            if (kind == ERROR) isUnknown = isUnknown || isForeign(message)
            if (kind == TAG) codec = codecOf(message) ?: codec
        } finally {
            GStreamer.run(DROP, message)
        }
    }

    private fun isForeign(message: MemorySegment): Boolean = Arena.ofConfined().use { arena ->
        val place = arena.allocate(ValueLayout.ADDRESS)
        GStreamer.run("gst_message_parse_error", message, place, MemorySegment.NULL)
        val failure = place.get(ValueLayout.ADDRESS, 0L).reinterpret(FAILURE_SIZE)
        val family = failure.get(ValueLayout.JAVA_INT, 0L)
        val code = failure.get(ValueLayout.JAVA_INT, CODE_PLACE)
        GStreamer.run(CLEAR, place)
        foreign.toList().any { [name, codes] -> family == GStreamer.integer(name) && code in codes }
    }

    /**
     * Returns the name of the codec of the picture as far as the pipeline told it.
     *
     * @return the name, such as `H.264`, or `null` when nothing was told yet.
     * @since 1.0.0
     */
    public fun videoCodec(): String? {
        listen()
        return codec
    }

    private fun codecOf(message: MemorySegment): String? = Arena.ofConfined().use { arena ->
        val place = arena.allocate(ValueLayout.ADDRESS)
        GStreamer.run("gst_message_parse_tag", message, place)
        val list = place.get(ValueLayout.ADDRESS, 0L)
        val isFound = GStreamer.integer("gst_tag_list_get_string", list, arena.allocateFrom("video-codec"), place) != 0
        GStreamer.run(DROP, list)
        val text = place.get(ValueLayout.ADDRESS, 0L).takeIf { isFound } ?: return null
        val found = Foreign.text(text)
        GStreamer.run("g_free", text)
        found
    }

    /**
     * Reads what kind of media an element takes in at the moment.
     *
     * @param T the type of what the block returns.
     * @param element the name of the element.
     * @param block receives the caps, which are only valid within it.
     * @return what the block returned, or `null` while the element has taken in nothing yet.
     * @since 1.0.0
     */
    public fun <T : Any> capsOf(element: String, block: (MemorySegment) -> T): T? {
        val found = elementOf(element)
        val pad = Arena.ofConfined().use { arena ->
            GStreamer.pointer("gst_element_get_static_pad", found, arena.allocateFrom("sink"))
        }
        val caps = GStreamer.pointer("gst_pad_get_current_caps", pad)
        val isKnown = caps.address() != 0L
        try {
            return caps.takeIf { isKnown }?.let(block)
        } finally {
            if (isKnown) GStreamer.run(DROP, caps)
            GStreamer.run(FORGET, pad)
            GStreamer.run(FORGET, found)
        }
    }

    /**
     * Asks how long the media lasts.
     *
     * @return the length, or `null` when nothing tells it.
     * @since 1.0.0
     */
    public fun length(): Duration? = Arena.ofConfined().use { arena ->
        val length = arena.allocate(ValueLayout.JAVA_LONG)
        val isKnown = GStreamer.integer("gst_element_query_duration", pipeline, TIME, length) != 0
        length.get(ValueLayout.JAVA_LONG, 0L).nanoseconds.takeIf { isKnown }
    }

    /**
     * Goes to another place.
     *
     * @param position the place.
     * @param isExact whether the next sample begins exactly there, instead of at the last place before it from which
     *   the media can be decoded.
     * @throws IllegalStateException if the pipeline cannot go there.
     * @since 1.0.0
     */
    public fun seek(position: Duration, isExact: Boolean) {
        val flags = FLUSH_EXACT.takeIf { isExact } ?: FLUSH_BEFORE
        val nanos = position.inWholeNanoseconds
        val isDone = GStreamer.integer("gst_element_seek_simple", pipeline, TIME, flags, nanos) != 0
        check(isDone) { "GStreamer cannot go to another place" }
    }

    /**
     * Changes a property of an element.
     *
     * @param element the name of the element.
     * @param property the name of the property.
     * @param value the value as `gst-launch-1.0` takes it.
     * @since 1.0.0
     */
    public fun change(element: String, property: String, value: String) {
        val found = elementOf(element)
        Arena.ofConfined().use { arena ->
            val [name, text] = listOf(property, value).map(arena::allocateFrom)
            GStreamer.run("gst_util_set_object_arg", found, name, text)
        }
        GStreamer.run(FORGET, found)
    }

    /**
     * Stops the pipeline and forgets its bytes.
     *
     * @since 1.0.0
     */
    public fun close() {
        bytes.close()
        drop()
    }

    private fun drop() {
        val _ = GStreamer.integer(CHANGE, pipeline, NOTHING)
        GStreamer.run(FORGET, sink)
        GStreamer.run(FORGET, pipeline)
        GStreamer.forget(bytes)
    }

    private companion object {
        const val CHANGE: String = "gst_element_set_state"
        const val FORGET: String = "gst_object_unref"
        const val DROP: String = "gst_mini_object_unref"
        const val PLAYING: Int = 4
        const val NOTHING: Int = 1
        const val TIME: Int = 3
        const val ERROR: Int = 2
        const val TAG: Int = 16
        const val FLUSH_EXACT: Int = 3
        const val FLUSH_BEFORE: Int = 37
        const val PATIENCE: Long = 100_000_000L
        const val KIND_PLACE: Long = 64L
        const val MESSAGES: Int = 1_024
        const val CLEAR: String = "g_clear_error"
        const val FAILURE_SIZE: Long = 16L
        const val CODE_PLACE: Long = 4L
        const val NOT_IMPLEMENTED: Int = 3
        const val TYPE_NOT_FOUND: Int = 4
        const val WRONG_TYPE: Int = 5
        const val CODEC_NOT_FOUND: Int = 6
        const val MISSING_PLUGIN: Int = 12

        val foreign: Map<String, Set<Int>> = mapOf(
            "gst_stream_error_quark" to setOf(NOT_IMPLEMENTED, TYPE_NOT_FOUND, WRONG_TYPE, CODEC_NOT_FOUND),
            "gst_core_error_quark" to setOf(MISSING_PLUGIN),
        )

        fun launched(script: String): MemorySegment = Arena.ofConfined().use { arena ->
            val failure = arena.allocate(ValueLayout.ADDRESS)
            val pipeline = GStreamer.pointer("gst_parse_launch", arena.allocateFrom(script), failure)
            val isWhole = failure.get(ValueLayout.ADDRESS, 0L).address() == 0L
            if (!isWhole) GStreamer.run(CLEAR, failure)
            if (!isWhole && pipeline.address() != 0L) GStreamer.run(FORGET, pipeline)
            check(isWhole) { "GStreamer lacks an element of the pipeline" }
            pipeline
        }
    }
}
