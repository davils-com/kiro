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

import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.CaptionPlace
import com.davils.kiro.platform.video.caption.CaptionSpan
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kiro.platform.video.play.VideoState
import kotlin.time.Duration.Companion.seconds

internal object ValueSamples {
    val all: List<ValueSample> get() = videos() + captions()

    private fun videos(): List<ValueSample> {
        val size = VideoSize(width = 4, height = 3)
        val info = VideoInfo(container = VideoContainer.Mp4, codec = VideoCodec.H264, size = size)
        val [damaged, closed] = listOf(VideoFailureReason.Damaged, VideoFailureReason.Closed).map(::VideoFailure)
        val state = VideoState()
        return listOf(
            ValueSample("VideoSize", listOf(size, size.copy(), size.copy(height = 2))),
            ValueSample("VideoInfo", listOf(info, info.copy(), info.copy(frameRate = 25.0, length = 1.seconds))),
            ValueSample("VideoFailure", listOf(damaged, VideoFailure(damaged.reason), closed)),
            ValueSample("VideoState", listOf(state, state.copy(), state.copy(info = info, failure = damaged))),
        )
    }

    private fun captions(): List<ValueSample> {
        val span = CaptionSpan("Hello")
        val place = CaptionPlace()
        val caption = Caption(start = 1.seconds, end = 2.seconds, spans = listOf(span))
        val captions = Captions(listOf(caption))
        val other = place.copy(top = 0f, start = 1f, align = CaptionAlign.End)
        return listOf(
            ValueSample("CaptionSpan", listOf(span, span.copy(), span.copy(voice = "Ann"))),
            ValueSample("CaptionPlace", listOf(place, place.copy(), other)),
            ValueSample("Caption", listOf(caption, caption.copy(), caption.copy(place = other))),
            ValueSample("Captions", listOf(captions, Captions(captions.all), Captions(emptyList()))),
        )
    }
}
