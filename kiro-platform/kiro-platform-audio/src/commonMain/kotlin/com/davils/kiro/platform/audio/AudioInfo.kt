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

package com.davils.kiro.platform.audio

import com.davils.kiro.platform.audio.tag.AudioTags
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * What a file says about its sound.
 *
 * @property container the kind of file.
 * @property codec how the samples are written.
 * @property format the shape of the sound.
 * @property frames the number of frames, or `null` when the file does not say it exactly.
 * @property length how long the sound lasts, estimated when [frames] is `null`, or `null` when nothing tells it, as
 *   for many a recording that broke off.
 * @property bitDepth the bits of one sample before it was encoded, or `null` for a codec that has none.
 * @property tags the title, the artist and whatever else the file says about the sound.
 * @since 1.0.0
 */
public class AudioInfo(
    public val container: AudioContainer,
    public val codec: AudioCodec,
    public val format: AudioFormat,
    public val frames: Long? = null,
    public val length: Duration? = frames?.let { count -> (count.toDouble() / format.sampleRate).seconds },
    public val bitDepth: Int? = null,
    public val tags: AudioTags = AudioTags.None,
) {
    /**
     * Returns a copy of this [AudioInfo] with the given values replaced and every other value kept.
     *
     * @param container the new value of [container].
     * @param codec the new value of [codec].
     * @param format the new value of [format].
     * @param frames the new value of [frames].
     * @param length the new value of [length].
     * @param bitDepth the new value of [bitDepth].
     * @param tags the new value of [tags].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: AudioContainer = this.container,
        codec: AudioCodec = this.codec,
        format: AudioFormat = this.format,
        frames: Long? = this.frames,
        length: Duration? = this.length,
        bitDepth: Int? = this.bitDepth,
        tags: AudioTags = this.tags,
    ): AudioInfo = AudioInfo(
        container = container,
        codec = codec,
        format = format,
        frames = frames,
        length = length,
        bitDepth = bitDepth,
        tags = tags,
    )

    override fun equals(other: Any?): Boolean = other is AudioInfo && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioInfo(" +
        "container=$container, " +
        "codec=$codec, " +
        "format=$format, " +
        "frames=${frames ?: UNKNOWN}, " +
        "length=${length ?: UNKNOWN}, " +
        "bitDepth=${bitDepth ?: UNKNOWN}, " +
        "tags=$tags)"

    private fun values(): List<Any?> = listOf(container, codec, format, frames, length, bitDepth, tags)

    private companion object {
        const val UNKNOWN: String = "unknown"
    }
}
