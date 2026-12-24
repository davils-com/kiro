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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.decode.internal.linux.GstVideo
import com.davils.kiro.platform.video.decode.internal.macos.MovieVideo
import com.davils.kiro.platform.video.decode.internal.windows.FoundationVideo
import com.davils.kore.core.annotation.DavilsInternal

private val openers: Map<String, suspend (SystemFilm, NativeBytes) -> RawVideo> = mapOf(
    "Mac" to MovieVideo::open,
    "Windows" to { film, source -> FoundationVideo.open(film = film, source = source) },
    "Linux" to GstVideo::open,
)

internal actual suspend fun systemDecoderOf(film: SystemFilm): RawVideo {
    val system = System.getProperty("os.name")
    val opener = openers.entries.firstOrNull { [name, _] -> Foreign.isAllowed && system.startsWith(name) }
    val open = opener?.value ?: throw VideoException(VideoFailureReason.NoCodecs)
    val source = NativeBytes(size = film.size, reading = film.reader::read)
    return builtOn(source::close) { source.watched(release = RawVideo::close) { open(film, source) } }
}
