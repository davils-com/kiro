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

package com.davils.kiro.platform.audio.session

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

private const val RATE: Int = 48_000

private const val VARIOUS: String = "Various"

private fun infoOf(vararg texts: Pair<AudioTag, String>, cover: AudioCover? = null): AudioInfo = AudioInfo(
    container = AudioContainer.Flac,
    codec = AudioCodec.Flac,
    format = AudioFormat(sampleRate = RATE, channels = 2),
    frames = RATE.toLong(),
    tags = AudioTags(texts = texts.toMap(), cover = cover),
)

class NowPlayingTest : FunSpec({
    test("the tags of a sound tell what to show") {
        val cover = AudioCover(type = "image/png", bytes = ByteString(1))
        val info = infoOf(
            AudioTag.Title to "Rain",
            AudioTag.Artist to "Ada",
            AudioTag.AlbumArtist to VARIOUS,
            AudioTag.Album to "Weather",
            cover = cover,
        )
        val expected = NowPlaying(title = "Rain", artist = "Ada", album = "Weather", length = 1.seconds, cover = cover)
        NowPlaying.of(info = info, fallback = "file") shouldBe expected
    }

    test("a sound without a title is called by its fallback, and by the artist of its album") {
        val found = NowPlaying.of(info = infoOf(AudioTag.AlbumArtist to VARIOUS), fallback = "file")
        found shouldBe NowPlaying(title = "file", artist = VARIOUS, length = 1.seconds)
    }

    test("a state outside its range is refused") {
        shouldThrow<IllegalArgumentException> { SessionState(position = (-1).seconds) }
        shouldThrow<IllegalArgumentException> { SessionState(speed = 0f) }
        shouldThrow<IllegalArgumentException> { SessionState(speed = Float.NaN) }
        shouldThrow<IllegalArgumentException> { SessionState(speed = Float.POSITIVE_INFINITY) }
    }
})
