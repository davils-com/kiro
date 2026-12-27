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

package com.davils.kiro.platform.audio.decode.internal.system.linux

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.system.Approach
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.watched
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.linux.GStreamer
import com.davils.kiro.platform.foreign.linux.GStreamerPipeline
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.DurationUnit

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class GstDecoder private constructor(
    private val source: NativeBytes,
    private val pipeline: GStreamerPipeline,
) : RawDecoder {
    private var waiting: FloatArray? = null
    private var waitingTime = 0L
    private var firstTime = Duration.ZERO
    private var known: AudioInfo? = null

    override val info: AudioInfo get() = checkNotNull(known) { "The sound is not open" }

    private suspend fun prepare(sound: SystemSound): Boolean {
        pipeline.start()
        val format = pull() ?: return false
        firstTime = waitingTime.nanoseconds.coerceAtLeast(Duration.ZERO)
        val length = sound.lengthOf(pipeline.length()?.minus(firstTime))
        known = AudioInfo(
            container = sound.container,
            codec = sound.codec ?: AudioCodec.Other,
            format = format,
            frames = sound.framesOf(length = length, format = format),
            length = length,
            tags = sound.tags,
        )
        return true
    }

    private suspend fun pull(): AudioFormat? {
        waiting = null
        var format: AudioFormat? = null
        while (format == null && !pipeline.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "GStreamer gives no sound" }
            format = taken()
        }
        val isOther = known != null && format != null && format != known?.format
        if (isOther) {
            waiting = null
            throw AudioException(AudioFailureReason.Unsupported)
        }
        return format
    }

    private fun taken(): AudioFormat? {
        val taken = isolated { pipeline.take(::formatAndKeep) }
        val isUnknown = taken.isFailure && pipeline.isUnknown
        if (isUnknown) throw AudioException(AudioFailureReason.Unsupported)
        return taken.getOrThrow()
    }

    private fun formatAndKeep(sample: MemorySegment): AudioFormat {
        val buffer = GStreamer.pointer("gst_sample_get_buffer", sample)
        waitingTime = timeOf(sample = sample, buffer = buffer)
        waiting = samplesOf(buffer)
        return formatOf(GStreamer.pointer("gst_sample_get_caps", sample))
    }

    private fun timeOf(sample: MemorySegment, buffer: MemorySegment): Long {
        val shown = buffer.reinterpret(TIME_PLACE + Long.SIZE_BYTES).get(ValueLayout.JAVA_LONG, TIME_PLACE)
        val segment = GStreamer.pointer("gst_sample_get_segment", sample)
        return GStreamer.long("gst_segment_to_stream_time", segment, TIME, shown)
    }

    private fun samplesOf(buffer: MemorySegment): FloatArray = Arena.ofConfined().use { arena ->
        val size = GStreamer.long("gst_buffer_get_size", buffer)
        val data = arena.allocate(size.coerceAtLeast(1L), Float.SIZE_BYTES.toLong())
        val _ = GStreamer.long("gst_buffer_extract", buffer, 0L, data, size)
        data.asSlice(0L, size).toArray(ValueLayout.JAVA_FLOAT)
    }

    private fun formatOf(caps: MemorySegment): AudioFormat = Arena.ofConfined().use { arena ->
        val structure = GStreamer.pointer("gst_caps_get_structure", caps, 0)
        val [rate, channels] = listOf("rate", "channels").map { name ->
            val found = arena.allocate(ValueLayout.JAVA_INT)
            val _ = GStreamer.integer("gst_structure_get_int", structure, arena.allocateFrom(name), found)
            found.get(ValueLayout.JAVA_INT, 0L)
        }
        formatOf(rate = rate.toLong(), channels = channels, position = 0L)
    }

    override suspend fun next(): FloatArray? = source.watched {
        if (waiting == null) {
            val _ = pull()
        }
        val samples = waiting
        waiting = null
        samples
    }

    override suspend fun seek(frame: Long): Long = source.watched {
        val near = Approach.of(frame = frame, format = info.format, first = firstTime, length = null)
        go(near.takeIf { info.container != AudioContainer.Other } ?: Duration.ZERO)
        if (waiting == null) go(Duration.ZERO)
        waiting?.let { first -> startOf(first) } ?: frame
    }

    private suspend fun go(position: Duration) {
        pipeline.seek(position = position, isExact = false)
        val _ = pull()
    }

    private suspend fun startOf(first: FloatArray): Long {
        val firstFrame = waitingFrame()
        val _ = pull()
        val second = waiting
        val start = (waitingFrame() - first.size / info.format.channels).takeIf { second != null } ?: firstFrame
        waiting = first + (second ?: FloatArray(0))
        return start
    }

    private fun waitingFrame(): Long {
        val time = waitingTime.nanoseconds - firstTime
        val seconds = time.toDouble(DurationUnit.SECONDS)
        return round(seconds * info.format.sampleRate).toLong()
    }

    override fun close() {
        pipeline.close()
    }

    companion object {
        private const val INPUT: String = "appsrc name=in ! decodebin caps=audio/x-raw(ANY) expose-all-streams=false"
        private const val OUTPUT: String = "audioconvert ! audio/x-raw,format=F32LE,layout=interleaved ! " +
            "appsink name=out sync=false max-buffers=8"
        private const val TIME_PLACE: Long = 72L
        private const val TIME: Int = 3

        suspend fun open(sound: SystemSound, source: NativeBytes): RawDecoder? {
            val pipeline = pipelineOf(sound = sound, source = source) ?: return null
            val decoder = GstDecoder(source = source, pipeline = pipeline)
            val isOpen = builtOn(pipeline::close) { decoder.prepare(sound) }
            if (!isOpen) pipeline.close()
            return decoder.takeIf { isOpen }
        }

        private fun pipelineOf(sound: SystemSound, source: NativeBytes): GStreamerPipeline? {
            if (!GStreamer.isReady) return null
            val script = "$INPUT sink-caps=${sound.kind.caps} ! $OUTPUT"
            val launched = isolated { GStreamerPipeline(script = script, bytes = source) }
            return launched.getOrNull()
        }
    }
}
