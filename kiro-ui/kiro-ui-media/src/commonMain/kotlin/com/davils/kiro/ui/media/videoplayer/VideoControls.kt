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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.slider.Slider
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The row of controls of a [VideoPlayer]: play and pause, the time, the slider that moves through the video, the sound
 * with its volume, the captions when there are any, the menu of speeds and the full screen. Each control reports a
 * [VideoAction] and changes nothing itself.
 *
 * @param state the state the controls show.
 * @param onAction receives the actions of the controls; pass [VideoPlayerState.apply] as well to keep the state.
 * @param modifier the modifier of the row.
 * @param hasCaptions whether the button for the captions is shown.
 * @param style the look, the icons and the texts of the controls.
 * @since 1.0.0
 */
@Composable
public fun VideoControls(
    state: VideoPlayerState,
    onAction: (VideoAction) -> Unit,
    modifier: Modifier = Modifier,
    hasCaptions: Boolean = false,
    style: VideoPlayerStyle = videoPlayerStyle(),
) {
    val row = Modifier
        .fillMaxWidth()
        .background(style.controlsContainer)
        .padding(style.controlsPadding)
    Row(
        modifier = modifier.then(row),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pause = VideoButton(icon = style.pauseIcon, label = style.pauseLabel) { onAction(VideoAction.Pause) }
        val play = VideoButton(icon = style.playIcon, label = style.playLabel) { onAction(VideoAction.Play) }
        IconControl(button = pause.takeIf { state.isPlaying } ?: play)
        val time = style.timeText(style.clockText(state.position), style.clockText(state.duration))
        Text(text = time, style = style.timeStyle, color = style.timeColor)
        Seek(state = state, onAction = onAction, style = style)
        Sound(state = state, onAction = onAction, style = style)
        if (hasCaptions) {
            val icon = style.captionsIcon.takeIf { state.areCaptionsShown } ?: style.captionsOffIcon
            IconControl(
                button = VideoButton(icon = icon, label = style.captionsLabel) { onAction(VideoAction.Captions) },
            )
        }
        Speed(state = state, onAction = onAction, style = style)
        val leave = VideoButton(icon = style.exitFullscreenIcon, label = style.exitFullscreenLabel) {
            onAction(VideoAction.Fullscreen)
        }
        val enter = VideoButton(
            icon = style.fullscreenIcon,
            label = style.fullscreenLabel,
        ) { onAction(VideoAction.Fullscreen) }
        IconControl(button = leave.takeIf { state.isFullscreen } ?: enter)
    }
}

private const val PERCENT: Float = 100f
private const val MILLIS_PER_SECOND: Float = 1000f

private fun secondsOf(time: Duration): Float = time.inWholeMilliseconds / MILLIS_PER_SECOND

@Composable
private fun IconControl(button: VideoButton) {
    Button(
        onClick = button.onClick,
        modifier = Modifier.semantics { contentDescription = button.label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Icon,
    ) { Icon(icon = button.icon, placement = IconPlacement.Inline) }
}

@Composable
private fun RowScope.Seek(state: VideoPlayerState, onAction: (VideoAction) -> Unit, style: VideoPlayerStyle) {
    NamedControl(name = style.seekLabel) {
        val length = secondsOf(state.duration)
        Slider(
            value = secondsOf(state.position),
            onValueChange = { seconds -> onAction(VideoAction.Seek(seconds.toDouble().seconds)) },
            modifier = Modifier.weight(1f),
            valueRange = 0f..length,
        )
    }
}

@Composable
private fun Sound(state: VideoPlayerState, onAction: (VideoAction) -> Unit, style: VideoPlayerStyle) {
    val level = 0f.takeIf { state.isMuted } ?: state.volume
    val loudness = style.quietIcon.takeIf { level <= style.quietLevel } ?: style.loudIcon
    val icon = style.mutedIcon.takeIf { level <= 0f } ?: loudness
    val label = style.unmuteLabel.takeIf { state.isMuted } ?: style.muteLabel
    IconControl(button = VideoButton(icon = icon, label = label) { onAction(VideoAction.Mute) })
    NamedControl(name = style.volumeLabel) {
        Slider(
            value = level * PERCENT,
            onValueChange = { percent -> onAction(VideoAction.Volume(percent / PERCENT)) },
            modifier = Modifier.width(style.volumeWidth.scaledWithText()),
            valueRange = 0f..PERCENT,
        )
    }
}

@Composable
private fun Speed(state: VideoPlayerState, onAction: (VideoAction) -> Unit, style: VideoPlayerStyle) {
    var isOpen by remember { mutableStateOf(false) }
    val current = style.rateText(state.rate)
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isExpanded -> isOpen = isExpanded },
        trigger = {
            Button(
                onClick = { isOpen = true },
                modifier = Modifier.semantics {
                    contentDescription = style.speedLabel
                    stateDescription = current
                },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Sm,
            ) { Text(text = current, style = style.timeStyle) }
        },
    ) {
        state.rates.forEach { rate ->
            radio(
                label = style.rateText(rate),
                value = rate,
                selected = state.rate,
                onSelect = { chosen ->
                    isOpen = false
                    onAction(VideoAction.Speed(chosen))
                },
            )
        }
    }
}
