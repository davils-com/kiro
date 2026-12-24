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

package com.davils.kiro.ui.media.fixture

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.play.VideoPlayer
import kotlinx.io.bytestring.ByteString

internal object Films {
    val source: MediaSource = mediaSourceOf(ByteString(ByteArray(1)))
    val sounds: AudioDecoders = AudioDecoders(isAskingSystem = false)

    fun decoders(film: ColorFilm): VideoDecoders = VideoDecoders(factories = listOf(film), isAskingSystem = false)

    fun player(film: ColorFilm): VideoPlayer =
        VideoPlayer(output = MuteOutput, decoders = decoders(film), sounds = sounds)
}
