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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionPlace
import com.davils.kiro.platform.video.caption.CaptionSpan
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.playback.rememberVideoPlayback
import com.davils.kiro.ui.media.videocaptions.VideoCaptions
import com.davils.kiro.ui.media.videoplayer.VideoPlayer
import com.davils.kiro.ui.media.videosurface.VideoSurface
import kotlin.time.Duration.Companion.seconds

private val filmCaptions = Captions(
    listOf(
        Caption(start = 0.seconds, end = 6.seconds, spans = listOf(CaptionSpan("The wind turns towards the evening."))),
        Caption(
            start = 6.seconds,
            end = 13.seconds,
            spans = listOf(
                CaptionSpan("The "),
                CaptionSpan(text = "Aurora", isItalic = true),
                CaptionSpan(" is on her way home."),
            ),
        ),
        Caption(
            start = 10.seconds,
            end = 20.seconds,
            spans = listOf(CaptionSpan("[Waves]")),
            place = CaptionPlace(top = 0f),
        ),
    ),
)

@Composable
internal fun VideoPlaybackDemo() {
    val film by rememberSampleFilm()
    val playback = rememberVideoPlayback(source = film)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VideoPlayer(
            state = playback.state,
            onAction = playback::onAction,
            modifier = Modifier.width(640.dp).aspectRatio(ratio = 16f / 10f),
            captions = { VideoCaptions(captions = filmCaptions, state = playback.state) },
        ) {
            VideoSurface(player = playback.player, modifier = Modifier.fillMaxSize())
        }
        playback.failure?.let { failure -> Text("This computer cannot play the film: ${failure.reason}") }
    }
}
