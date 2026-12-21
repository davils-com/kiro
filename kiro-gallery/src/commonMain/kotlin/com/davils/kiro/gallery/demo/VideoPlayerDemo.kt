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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.media.videoplayer.VideoPlayer
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState
import com.davils.kiro.ui.media.videoplayer.rememberVideoPlayerState
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun VideoPlayerDemo() {
    val state = rememberVideoPlayerState(duration = 2.minutes)
    PlaybackClock(state = state)
    VideoPlayer(
        state = state,
        onAction = state::apply,
        modifier = Modifier.width(640.dp).aspectRatio(ratio = 16f / 10f),
    ) {
        Image(
            painter = rememberSampleLandscape(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
internal fun PlaybackClock(state: VideoPlayerState) {
    LaunchedEffect(state.isPlaying) {
        var last = withFrameMillis { it }
        while (state.isPlaying) {
            val now = withFrameMillis { it }
            state.advance(by = ((now - last) * state.rate).toDouble().milliseconds)
            last = now
        }
    }
}
