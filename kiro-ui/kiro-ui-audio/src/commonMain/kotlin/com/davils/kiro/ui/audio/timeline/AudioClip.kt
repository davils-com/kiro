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

package com.davils.kiro.ui.audio.timeline

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

/**
 * A clip as editing programs show it on a track, the bar of a piece of a recording: a tinted header with its name and
 * the icons of a muted or locked clip, the waveform of the part it plays scaled by its gain, the curves of its fades
 * and the line of its gain. A tap selects it; a drag on its body moves it, a drag on an edge trims it, a drag on the
 * handle of a fade changes the fade and a drag on the line of the gain changes the gain. Every change is only asked
 * for through [onAction]; a locked clip asks for none of them.
 *
 * The clip is a stop of the Tab key. Enter and the space bar select it, the arrow keys left and right move it, and up
 * and down change its gain. With Shift held they trim its end and change its fade-out, with Alt its start and its
 * fade-in.
 *
 * The clip is as wide as its length at [zoom], but shows no more of it than there is room, and fills the height its
 * track gives it.
 *
 * @param clip the clip to show.
 * @param zoom the zoom of the timeline in density-independent pixels per second.
 * @param onAction receives what the user asks the clip to do.
 * @param modifier the modifier of the clip.
 * @param isSelected whether the clip is selected.
 * @param style the style of the clip.
 * @param badges the icons at the end of the header; by default the icons of a muted and of a locked clip.
 * @since 1.0.0
 */
@Composable
public fun AudioClip(
    clip: Clip,
    zoom: Float,
    onAction: (TimelineAction) -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    style: AudioClipStyle = audioClipStyle(),
    badges: @Composable RowScope.() -> Unit = { ClipBadges(clip = clip, style = style) },
) {
    ClipView(
        clip = clip,
        zoom = zoom,
        onAction = onAction,
        modifier = modifier,
        isSelected = isSelected,
        style = style,
        badges = badges,
    )
}
