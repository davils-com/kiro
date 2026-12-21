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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.videoplayer.VideoPlayer
import com.davils.kiro.ui.media.videoplayer.rememberVideoPlayerState
import kotlin.time.Duration.Companion.seconds

private val lines = listOf(
    "The survey starts at the northern ridge.",
    "Each mast is checked twice a year.",
    "Damage is logged with a photo and a position.",
    "The report goes out the same evening.",
)

@Composable
internal fun VideoPlayerCaptionsDemo() {
    val state = rememberVideoPlayerState(duration = 40.seconds)
    PlaybackClock(state = state)
    VideoPlayer(
        state = state,
        onAction = state::apply,
        modifier = Modifier.width(640.dp).aspectRatio(ratio = 16f / 9f),
        captions = {
            val line = lines[(state.position.inWholeSeconds / 10).toInt().coerceAtMost(lines.lastIndex)]
            Text(
                text = line,
                modifier = Modifier
                    .background(theme.colors.surface.overlay, theme.radii.shape(theme.radii.sm))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
        },
    ) {
        Image(
            painter = rememberSampleLandscape(isGraded = false),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
