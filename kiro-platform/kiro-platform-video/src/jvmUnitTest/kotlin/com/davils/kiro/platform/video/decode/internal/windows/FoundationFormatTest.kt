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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.video.decode.internal.windows

import com.davils.kiro.platform.foreign.windows.MediaShape
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoSize
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private const val WIDTH: Int = 720

private const val HEIGHT: Int = 576

private const val FRAMES: Int = 30_000

private const val SECONDS: Int = 1_001

private const val QUARTER: Int = 90

private const val HALF: Int = 180

private const val THREE_QUARTERS: Int = 270

private fun codeOf(letters: String): Int = letters.foldIndexed(0) { index, code, letter ->
    code or (letter.code shl index * Byte.SIZE_BITS)
}

private fun formatOf(
    pixel: Pair<Int, Int> = 0 to 0,
    rate: Pair<Int, Int> = 0 to 0,
    codec: String = "H264",
    degrees: Int = 0,
    container: VideoContainer = VideoContainer.Mp4,
    shown: VideoSize? = null,
): FoundationFormat {
    val shape = MediaShape(
        width = WIDTH,
        height = HEIGHT,
        across = pixel.first,
        down = pixel.second,
        frames = rate.first,
        seconds = rate.second,
        codec = codeOf(codec),
        degrees = degrees,
    )
    return FoundationFormat(shape = shape, length = 5.seconds, container = container, shown = shown)
}

class FoundationFormatTest : FunSpec({
    test("a plain film is what Windows tells") {
        val info = formatOf(rate = FRAMES to SECONDS).info
        info.container shouldBe VideoContainer.Mp4
        info.codec shouldBe VideoCodec.H264
        info.size shouldBe VideoSize(width = WIDTH, height = HEIGHT)
        info.frameRate shouldBe FRAMES.toDouble() / SECONDS
        info.length shouldBe 5.seconds
    }

    test("pixels that are no squares widen the picture") {
        formatOf(pixel = 64 to 45).info.size shouldBe VideoSize(width = 1_024, height = HEIGHT)
    }

    test("what the file does not tell is not made up") {
        formatOf(pixel = 1 to 0).info.size shouldBe VideoSize(width = WIDTH, height = HEIGHT)
        formatOf(rate = 25 to 0).info.frameRate shouldBe null
        formatOf(codec = "abcd").info.codec shouldBe VideoCodec.Other
    }

    test("the rows a codec adds to a picture are no part of the film") {
        val film = VideoSize(width = WIDTH, height = HEIGHT - 8)
        formatOf(shown = film).info.size shouldBe film
        formatOf(shown = film, degrees = QUARTER).info.size shouldBe VideoSize(width = film.height, height = WIDTH)
        formatOf(shown = film, pixel = 64 to 45).info.size shouldBe film.copy(width = 1_024)
        val whole = VideoSize(width = WIDTH, height = HEIGHT)
        listOf(whole.copy(height = HEIGHT + 8), whole.copy(width = WIDTH / 2)).forEach { other ->
            formatOf(shown = other).info.size shouldBe whole
        }
    }

    test("the rate Windows makes up for Matroska is not handed on") {
        formatOf(rate = FRAMES to SECONDS, container = VideoContainer.Matroska).info.frameRate shouldBe null
    }

    test("a film that lies on its side stands up") {
        val upright = VideoSize(width = WIDTH, height = HEIGHT)
        val lying = VideoSize(width = HEIGHT, height = WIDTH)
        val sizes = listOf(0, QUARTER, HALF, THREE_QUARTERS).map { degrees -> formatOf(degrees = degrees) }
        sizes.map(FoundationFormat::turns) shouldBe sizes.indices.toList()
        sizes.map { format -> format.info.size } shouldBe listOf(upright, lying, upright, lying)
        sizes.map { format -> format.lying(upright) } shouldBe listOf(upright, lying, upright, lying)
        formatOf(degrees = -QUARTER).turns shouldBe formatOf(degrees = THREE_QUARTERS).turns
    }
})
