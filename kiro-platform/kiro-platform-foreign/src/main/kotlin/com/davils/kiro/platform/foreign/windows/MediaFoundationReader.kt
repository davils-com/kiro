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
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlin.time.Duration

/**
 * Reads one stream of a file, its first sound or its first film, with the codecs of Windows.
 *
 * Choose the format with [listen] or [watch] before the first [take].
 *
 * @param bytes what the reader reads. They are closed with it.
 * @param type the media type of the bytes, or `null` to let Windows find it.
 * @param isFilm whether the pictures are read and not the sound.
 * @throws IllegalStateException if Windows cannot read them.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class MediaFoundationReader(private val bytes: NativeBytes, type: String?, isFilm: Boolean) {
    init {
        NativeLibrary.checkPresent()
    }

    private val media: Long =
        MediaLibrary.open(source = MediaBytes(bytes), size = bytes.size, type = type, isFilm = isFilm)

    /**
     * Whether the last sample was taken.
     *
     * @since 1.0.0
     */
    public var isOver: Boolean = false
        private set

    /**
     * Whether the file went on in another format than the one that was chosen, which its samples no longer fit.
     *
     * @since 1.0.0
     */
    public var isChanged: Boolean = false
        private set

    /**
     * Asks how long the media lasts.
     *
     * @return the length, or `null` when nothing tells it.
     * @throws IllegalStateException if the reader is closed.
     * @since 1.0.0
     */
    public fun length(): Duration? = timeOf(MediaLibrary.length(media))

    /**
     * Reads how the pictures of a film lie in the file.
     *
     * @return their shape.
     * @throws IllegalStateException if the reader is closed or the file does not tell it.
     * @since 1.0.0
     */
    public fun shape(): MediaShape {
        val facts = MediaLibrary.shape(media).iterator()
        return MediaShape(
            width = facts.nextInt(),
            height = facts.nextInt(),
            across = facts.nextInt(),
            down = facts.nextInt(),
            frames = facts.nextInt(),
            seconds = facts.nextInt(),
            codec = facts.nextInt(),
            degrees = facts.nextInt(),
        )
    }

    /**
     * Asks for the sound as floating point numbers and decodes its beginning, because some codecs know the rate and the
     * channels only then.
     *
     * @return the format of the samples.
     * @throws IllegalStateException if Windows cannot decode the sound.
     * @since 1.0.0
     */
    public fun listen(): MediaSound {
        val [rate, channels] = MediaLibrary.listen(media)
        return MediaSound(rate = rate, channels = channels)
    }

    /**
     * Asks for the pictures in a size, which may change while the film runs. Windows turns them upright itself, so the
     * size is the one of an upright picture. It forgets the pictures it decoded ahead, which [seek] brings back.
     *
     * @param width the width in pixels.
     * @param height the height in pixels.
     * @return the format Windows gives.
     * @throws IllegalStateException if Windows cannot decode the pictures.
     * @since 1.0.0
     */
    public fun watch(width: Int, height: Int): MediaPictures {
        val [givenWidth, givenHeight, stride] =
            MediaLibrary.watch(media = media, width = width, height = height)
        return MediaPictures(width = givenWidth, height = givenHeight, stride = stride)
    }

    /**
     * Goes to the last place at or before a position from which the media can be decoded.
     *
     * @param position the position.
     * @throws IllegalStateException if the reader cannot go there.
     * @since 1.0.0
     */
    public fun seek(position: Duration) {
        MediaLibrary.seek(media = media, position = WindowsTime.ticksOf(position))
        isOver = false
    }

    /**
     * Reads the next sample.
     *
     * @param T the type of what the block returns.
     * @param block receives the sample, which is only valid within it.
     * @return what the block returned, or `null` when this step gave no sample or one that no longer fits.
     * @throws IllegalStateException if the reader failed.
     * @since 1.0.0
     */
    public fun <T : Any> take(block: (MediaSample) -> T?): T? {
        val told = LongArray(FACTS)
        val id = MediaLibrary.take(media = media, told = told)
        try {
            val [end, broken, time, duration, change] = told
            isOver = end != NO
            isChanged = change != NO
            check(broken == NO) { "Media Foundation cannot read the media" }
            val sample = MediaSample(id = id, time = WindowsTime.of(time), duration = timeOf(duration))
            return sample.takeUnless { id == NO || isChanged }?.let(block)
        } finally {
            if (id != NO) MediaLibrary.release(id)
        }
    }

    /**
     * Forgets the bytes and closes the reader, which ends a call that still runs on another thread.
     *
     * @since 1.0.0
     */
    public fun close() {
        bytes.close()
        MediaLibrary.close(media)
    }

    private fun timeOf(ticks: Long): Duration? = ticks.takeIf { found -> found >= 0L }?.let(WindowsTime::of)

    /**
     * Knows whether there are codecs.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val FACTS: Int = 5
        private const val NO: Long = 0L

        /**
         * Whether Windows has Media Foundation, which its editions without media features leave out.
         *
         * @since 1.0.0
         */
        public val isReady: Boolean
            get() = NativeLibrary.isPresent && isolated(MediaLibrary::isReady).getOrDefault(false)
    }
}
