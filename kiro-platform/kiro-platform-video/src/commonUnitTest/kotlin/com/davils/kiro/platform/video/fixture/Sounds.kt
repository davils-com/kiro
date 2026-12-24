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
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.DurationUnit

internal object Sounds {
    private const val RATE: Int = 8_000
    private const val HEAD: Int = 36
    private const val FORMAT: Int = 16
    private const val BITS: Int = 16

    val silence: MediaSource = mediaSourceOf(ByteString("this is not a sound at all".encodeToByteArray()))

    fun of(length: Duration): MediaSource {
        val size = (length.toDouble(DurationUnit.SECONDS) * RATE).toInt() * Short.SIZE_BYTES
        val head = "RIFF".encodeToByteArray() + whole(HEAD + size) + "WAVEfmt ".encodeToByteArray() + whole(FORMAT)
        val speed = whole(RATE) + whole(RATE * Short.SIZE_BYTES)
        val format = half(1) + half(1) + speed + half(Short.SIZE_BYTES) + half(BITS)
        return mediaSourceOf(ByteString(head + format + "data".encodeToByteArray() + whole(size) + ByteArray(size)))
    }

    private fun whole(number: Int): ByteArray =
        ByteArray(Int.SIZE_BYTES) { index -> (number ushr index * Byte.SIZE_BITS).toByte() }

    private fun half(number: Int): ByteArray = whole(number).copyOf(Short.SIZE_BYTES)
}
