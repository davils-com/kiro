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

package com.davils.kiro.ui.media.videosurface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.platform.video.play.VideoPlayer
import com.davils.kiro.ui.media.videosurface.internal.FramePicture
import com.davils.kiro.ui.media.videosurface.internal.FrameSpace

/**
 * Shows the pictures of a [VideoPlayer], such as in the content of the
 * [VideoPlayer][com.davils.kiro.ui.media.videoplayer.VideoPlayer] with its controls.
 *
 * Give it a size, for it has none of its own. The pictures are drawn like everything else, so other content can lie
 * over them and they follow every modifier. The player makes them no larger than they are shown.
 *
 * @param player what plays.
 * @param modifier the modifier of the surface.
 * @param label what a screen reader says for the video, or `null` when something around it already does.
 * @param style the look of the surface.
 * @since 1.0.0
 */
@Composable
public fun VideoSurface(
    player: VideoPlayer,
    modifier: Modifier = Modifier,
    label: String? = null,
    style: VideoSurfaceStyle = videoSurfaceStyle(),
) {
    val picture = remember(player) { FramePicture() }
    val space = remember(player, style.scale) { FrameSpace(player = player, scale = style.scale) }
    DisposableEffect(picture) {
        onDispose { picture.close() }
    }
    LaunchedEffect(picture) { player.frame.collect { frame -> picture.show(frame) } }
    LaunchedEffect(space) { space.follow() }
    val spoken = Modifier.semantics {
        role = Role.Image
        contentDescription = label.orEmpty()
    }
    val name = spoken.takeIf { label != null } ?: Modifier
    val drawing = Modifier
        .onSizeChanged { size -> space.size = size }
        .clipToBounds()
        .background(style.container)
        .drawBehind { picture.draw(scope = this, scale = style.scale) }
    Spacer(modifier = modifier.then(name).then(drawing))
}
