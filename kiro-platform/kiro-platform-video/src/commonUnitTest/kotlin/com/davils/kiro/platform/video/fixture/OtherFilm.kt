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
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoderFactory
import kotlinx.io.bytestring.ByteString

internal class OtherFilm(
    private val film: FakeFilm = FakeFilm(),
    private val change: (FakeDecoder) -> VideoDecoder,
) : VideoDecoderFactory {
    val decoders: List<FakeDecoder> get() = film.decoders

    @Suppress("MissingUseCall")
    override suspend fun open(source: MediaSource, head: ByteString): VideoDecoder {
        film.open(source = source, head = head)
        return change(decoders.last())
    }
}
