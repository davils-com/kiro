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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.media.videocaptions.VideoCaptionsStyles
import com.davils.kiro.ui.media.videosurface.VideoSurfaceStyles

internal fun videoSamples(): List<ValueSample> {
    val theme = Theme.light()
    val surface = VideoSurfaceStyles.Default.resolve(theme)
    val captions = VideoCaptionsStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "VideoSurfaceStyle",
            value = surface,
            copy = surface.copy(),
            changed = surface.copy(container = Color.Red),
        ),
        ValueSample(
            name = "VideoCaptionsStyle",
            value = captions,
            copy = captions.copy(),
            changed = captions.copy(gap = 1.dp),
        ),
    )
}
