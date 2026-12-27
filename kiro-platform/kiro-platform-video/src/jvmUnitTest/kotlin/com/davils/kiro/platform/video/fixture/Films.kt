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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.fold
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

internal object Films {
    const val FILM: String = "film.mp4"
    const val TURNED: String = "turned.mp4"
    const val LARGE: String = "large.mp4"
    const val PIECES: String = "pieces.mp4"
    private const val PIXEL: Int = 4
    private const val LAST: Int = 3
    private const val STRONG: Int = 128
    private const val GREEN: Int = 1
    private const val RED: Int = 2

    private val colors: Map<List<Boolean>, String> = mapOf(
        listOf(true, false, false) to "red",
        listOf(false, true, false) to "green",
        listOf(false, false, true) to "blue",
        listOf(true, true, true) to "white",
    )

    fun bytesOf(name: String): ByteArray {
        val stream = Films::class.java.getResourceAsStream("/film/$name")
        return checkNotNull(stream) { "No film $name" }.use { film -> film.readBytes() }
    }

    fun sourceOf(name: String): MediaSource = mediaSourceOf(ByteString(bytesOf(name)))

    suspend fun open(name: String): VideoDecoder = open(sourceOf(name))

    suspend fun open(source: MediaSource): VideoDecoder {
        val decoders = VideoDecoders()
        return decoders.open(source).fold(onSuccess = { found -> found }, onFailure = { failure -> error("$failure") })
    }

    suspend fun next(decoder: VideoDecoder): VideoFrame? =
        decoder.read().fold(onSuccess = { frame -> frame }, onFailure = { failure -> error("$failure") })

    suspend fun rest(decoder: VideoDecoder): List<VideoFrame> {
        val frames = mutableListOf<VideoFrame>()
        var frame = next(decoder)
        while (frame != null) {
            frames += frame
            frame = next(decoder)
        }
        return frames
    }

    fun distance(time: Duration?, other: Duration): Duration {
        val difference = time?.minus(other) ?: Duration.INFINITE
        return difference.absoluteValue
    }

    fun colorsOf(frame: VideoFrame): List<String> = listOf(1 to 1, LAST to 1, 1 to 2, LAST to 2).map { [x, y] ->
        colorAt(frame = frame, x = frame.size.width * x / PIXEL, y = frame.size.height * y / PIXEL + 2)
    }

    fun shareOf(frame: VideoFrame): Double {
        val row = frame.size.height - PIXEL
        val lit = (0 until frame.size.width).count { x -> colorAt(frame = frame, x = x, y = row) == "white" }
        return lit.toDouble() / frame.size.width
    }

    private fun colorAt(frame: VideoFrame, x: Int, y: Int): String {
        val place = (y * frame.size.width + x) * PIXEL
        val lit = frame.read { bytes ->
            listOf(RED, GREEN, 0).map { index -> bytes[place + index].toUByte() >= STRONG.toUByte() }
        }
        return colors[lit] ?: "other"
    }
}
