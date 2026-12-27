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

package com.davils.kiro.ui.media.videoplayer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.clockOf
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Captions
import com.davils.kiro.ui.icons.lucide.CaptionsOff
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Maximize
import com.davils.kiro.ui.icons.lucide.Minimize
import com.davils.kiro.ui.icons.lucide.Pause
import com.davils.kiro.ui.icons.lucide.Play
import com.davils.kiro.ui.icons.lucide.Volume1
import com.davils.kiro.ui.icons.lucide.Volume2
import com.davils.kiro.ui.icons.lucide.VolumeX
import com.davils.kiro.ui.media.texts.MediaTexts
import kotlin.time.Duration.Companion.seconds

private const val QUIET: Float = 0.5f
private const val SEEK_SECONDS: Int = 5

private val seekKeys: Map<Key, Int> = mapOf(Key.DirectionLeft to -1, Key.DirectionRight to 1)

/**
 * The frame and the controls around a video that the caller plays: the video above, a row of controls below it, and
 * the captions over the video while they are shown.
 *
 * The player decodes and loads nothing. With
 * [rememberVideoPlayback][com.davils.kiro.ui.media.playback.rememberVideoPlayback] Kiro plays the video, and a
 * [VideoSurface][com.davils.kiro.ui.media.videosurface.VideoSurface] in [content] and
 * [VideoCaptions][com.davils.kiro.ui.media.videocaptions.VideoCaptions] in [captions] show it. With another playback
 * the caller draws the video, moves [state] on as the playback reports and hands every [VideoAction] to it, and to
 * [VideoPlayerState.apply] to keep the state. A click on
 * the video or enter while the keyboard is on it starts and pauses the playback, and the arrow keys move it by the seek
 * step of the style. A full screen is only asked for: the caller shows the player where [VideoPlayerState.isFullscreen]
 * says. The size of the player comes from the modifier, such as a width and an aspect ratio.
 *
 * @param state the state the player shows.
 * @param onAction receives the actions of the player and its controls.
 * @param modifier the modifier of the player, such as its size.
 * @param style the look, the icons, the steps and the texts of the player.
 * @param captions the captions over the video while they are shown, or `null` for a video without captions, which
 *   leaves out the button for them.
 * @param controls the row below the video, the [VideoControls] by default.
 * @param content the video.
 * @since 1.0.0
 */
@Composable
public fun VideoPlayer(
    state: VideoPlayerState,
    onAction: (VideoAction) -> Unit,
    modifier: Modifier = Modifier,
    style: VideoPlayerStyle = videoPlayerStyle(),
    captions: (@Composable BoxScope.() -> Unit)? = null,
    controls: @Composable () -> Unit = {
        VideoControls(state = state, onAction = onAction, hasCaptions = captions != null, style = style)
    },
    content: @Composable BoxScope.() -> Unit,
) {
    val frame = Modifier
        .clip(style.shape)
        .surface(shape = style.shape, color = style.container, border = style.border)
    Column(modifier = modifier.then(frame)) {
        val source = remember { MutableInteractionSource() }
        val toggle = VideoAction.Pause.takeIf { state.isPlaying } ?: VideoAction.Play
        val seeking = Modifier.onKeyEvent { event ->
            val isPressed = event.type == KeyEventType.KeyDown && !event.isChord
            val direction = seekKeys[event.key]?.takeIf { isPressed }
            direction?.let { sign -> onAction(VideoAction.Seek(state.position + style.seekStep * sign)) }
            direction != null
        }
        val video = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(seeking)
            .semantics { contentDescription = style.videoLabel }
            .focusAnchor()
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onAction(toggle) }
        Box(modifier = video) {
            content()
            val shown = captions?.takeIf { state.areCaptionsShown }
            shown?.let { caption ->
                Box(modifier = Modifier.align(Alignment.BottomCenter).padding(style.captionsPadding)) { caption() }
            }
            val ring = Modifier
                .matchParentSize()
                .focusOutline(
                    source = source,
                    shape = style.shape,
                    color = style.focusRing.color,
                    width = style.focusRing.width,
                )
            Box(modifier = ring)
        }
        controls()
    }
}

internal fun defaultVideoPlayerStyle(theme: Theme): VideoPlayerStyle {
    val colors = theme.colors
    val texts = MediaTexts.videoPlayer
    val formats = theme.formats
    return VideoPlayerStyle(
        shape = theme.radii.shape(theme.radii.lg),
        container = colors.media,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        focusRing = Border(width = theme.borders.thick, color = colors.stroke.focus),
        captionsPadding = theme.spacing(steps = 4f),
        controlsContainer = colors.surface.raised,
        controlsPadding = theme.spacing(steps = 2f),
        gap = theme.spacing(steps = 2f),
        timeStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        timeColor = colors.content.subtle,
        volumeWidth = theme.spacing(steps = 20f),
        quietLevel = QUIET,
        seekStep = SEEK_SECONDS.seconds,
        playIcon = Lucide.Play,
        pauseIcon = Lucide.Pause,
        loudIcon = Lucide.Volume2,
        quietIcon = Lucide.Volume1,
        mutedIcon = Lucide.VolumeX,
        captionsIcon = Lucide.Captions,
        captionsOffIcon = Lucide.CaptionsOff,
        fullscreenIcon = Lucide.Maximize,
        exitFullscreenIcon = Lucide.Minimize,
        clockText = ::clockOf,
        videoLabel = texts.video.text(formats),
        playLabel = texts.play.text(formats),
        pauseLabel = texts.pause.text(formats),
        seekLabel = texts.seek.text(formats),
        timeText = { position, duration -> texts.time(position = position, duration = duration).text(formats) },
        muteLabel = texts.mute.text(formats),
        unmuteLabel = texts.unmute.text(formats),
        volumeLabel = texts.volume.text(formats),
        speedLabel = texts.speed.text(formats),
        rateText = { rate -> texts.rate(rate = Decimal.of(rate.toDouble())).text(formats) },
        captionsLabel = texts.captions.text(formats),
        fullscreenLabel = texts.fullscreen.text(formats),
        exitFullscreenLabel = texts.exitFullscreen.text(formats),
    )
}
