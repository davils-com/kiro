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

package com.davils.kiro.platform.video.frame

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.internal.FramePixels
import com.davils.kiro.platform.video.frame.internal.HeapPixels
import com.davils.kiro.platform.video.frame.internal.Owners
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

/**
 * One picture of a video.
 *
 * Its memory is used again for later pictures once it is released. A player releases a frame when the next one takes
 * its place; whoever read a frame from a decoder may release it. A frame nobody releases is only collected later.
 *
 * @property size the size of the picture.
 * @property time when the picture is shown, from the start of the video.
 * @since 1.0.0
 */
public class VideoFrame internal constructor(
    public val size: VideoSize,
    public val time: Duration,
    private val pixels: FramePixels,
) {
    private val owners = Owners(pixels::release)

    /**
     * Creates a frame from its pixels, such as in a decoder of the application.
     *
     * @param size the size of the picture.
     * @param time when the picture is shown, from the start of the video.
     * @param bytes four bytes for every pixel, blue, green, red and 255, row by row from the top. They are not copied.
     * @throws IllegalArgumentException if [bytes] do not fill [size].
     * @since 1.0.0
     */
    public constructor(size: VideoSize, time: Duration, bytes: ByteArray) : this(
        size = size,
        time = time,
        pixels = HeapPixels(bytes),
    ) {
        require(bytes.size == size.width * size.height * Limits.PIXEL) { "$size needs more or fewer bytes" }
    }

    /**
     * Reads the pixels.
     *
     * @param T the type of what the block returns.
     * @param block receives four bytes for every pixel, blue, green, red and 255, row by row from the top. They change
     *   after the block has returned.
     * @return what the block returned, or `null` when the frame was already released.
     * @since 1.0.0
     */
    public fun <T : Any> read(block: (ByteArray) -> T): T? = owners.held { block(pixels.bytes()) }

    /**
     * Hands out the picture as the platform holds it, to draw it without another copy.
     *
     * @param T the type of what the block returns.
     * @param block receives the bytes as in [read] on the JVM and an `ImageData` in the browser.
     * @return what the block returned, or `null` when the frame was already released.
     * @since 1.0.0
     */
    @DavilsInternal
    public fun <T : Any> draw(block: (Any) -> T): T? = owners.held { block(pixels.surface) }

    /**
     * Gives the memory of the picture back. A frame can be released more than once.
     *
     * @since 1.0.0
     */
    public fun release() {
        owners.leave()
    }

    override fun toString(): String = "VideoFrame(size=$size, time=$time)"
}
