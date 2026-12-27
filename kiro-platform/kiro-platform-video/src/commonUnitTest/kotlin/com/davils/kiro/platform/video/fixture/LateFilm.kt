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

internal object LateFilm {
    fun of(start: Duration): MediaSource {
        val edits = Mp4File.edits(start.inWholeMilliseconds.toInt(), -1, 1, Mp4File.SCALE, 0, 1)
        val sound = Mp4File.track(kind = "soun", edits = edits)
        return mediaSourceOf(ByteString(Mp4File.of(Mp4File.header, Mp4File.track("vide"), sound)))
    }
}
