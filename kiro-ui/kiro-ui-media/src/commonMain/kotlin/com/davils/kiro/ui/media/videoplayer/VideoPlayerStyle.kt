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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look, the icons, the steps and the texts of a [VideoPlayer] and its [VideoControls].
 *
 * @property shape the shape of the player.
 * @property container the color behind the video where it does not fill the player.
 * @property border the border of the player.
 * @property focusRing the ring around the video while the keyboard is on it.
 * @property captionsPadding the space between the captions and the edges of the video.
 * @property controlsContainer the color of the row of controls.
 * @property controlsPadding the space around the controls in their row.
 * @property gap the space between two controls.
 * @property timeStyle the text style of the time.
 * @property timeColor the color of the time.
 * @property volumeWidth the width of the slider for the volume.
 * @property quietLevel the volume up to which the button for the sound shows the quiet icon.
 * @property seekStep how far the arrow keys move the playback while the keyboard is on the video.
 * @property playIcon the icon of the button that starts the playback.
 * @property pauseIcon the icon of the button that pauses the playback.
 * @property loudIcon the icon of the button for the sound above the quiet level.
 * @property quietIcon the icon of the button for the sound up to the quiet level.
 * @property mutedIcon the icon of the button for the sound while it is muted.
 * @property captionsIcon the icon of the button that hides the captions.
 * @property captionsOffIcon the icon of the button that shows the captions.
 * @property fullscreenIcon the icon of the button that asks for the full screen.
 * @property exitFullscreenIcon the icon of the button that leaves the full screen.
 * @property clockText the text of a time in the video, such as `1:05`.
 * @property videoLabel the spoken name of the video, which starts and pauses it.
 * @property playLabel the spoken name of the button that starts the playback.
 * @property pauseLabel the spoken name of the button that pauses the playback.
 * @property seekLabel the spoken name of the slider that moves through the video.
 * @property timeText the time played and the length of the video, from their clock texts.
 * @property muteLabel the spoken name of the button that turns the sound off.
 * @property unmuteLabel the spoken name of the button that turns the sound on again.
 * @property volumeLabel the spoken name of the slider for the volume.
 * @property speedLabel the spoken name of the button that opens the menu of speeds.
 * @property rateText the text of a speed as a factor of the normal speed, such as `1.5×`.
 * @property captionsLabel the spoken name of the button that shows or hides the captions.
 * @property fullscreenLabel the spoken name of the button that asks for the full screen.
 * @property exitFullscreenLabel the spoken name of the button that leaves the full screen.
 * @since 1.0.0
 */
@Immutable
public class VideoPlayerStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val focusRing: Border,
    public val captionsPadding: Dp,
    public val controlsContainer: Color,
    public val controlsPadding: Dp,
    public val gap: Dp,
    public val timeStyle: TextStyle,
    public val timeColor: Color,
    public val volumeWidth: Dp,
    public val quietLevel: Float,
    public val seekStep: Duration,
    public val playIcon: IconGraphic,
    public val pauseIcon: IconGraphic,
    public val loudIcon: IconGraphic,
    public val quietIcon: IconGraphic,
    public val mutedIcon: IconGraphic,
    public val captionsIcon: IconGraphic,
    public val captionsOffIcon: IconGraphic,
    public val fullscreenIcon: IconGraphic,
    public val exitFullscreenIcon: IconGraphic,
    public val clockText: (time: Duration) -> String,
    public val videoLabel: String,
    public val playLabel: String,
    public val pauseLabel: String,
    public val seekLabel: String,
    public val timeText: (position: String, duration: String) -> String,
    public val muteLabel: String,
    public val unmuteLabel: String,
    public val volumeLabel: String,
    public val speedLabel: String,
    public val rateText: (rate: Float) -> String,
    public val captionsLabel: String,
    public val fullscreenLabel: String,
    public val exitFullscreenLabel: String,
) {
    /**
     * Returns a copy of this [VideoPlayerStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        focusRing: Border = this.focusRing,
        captionsPadding: Dp = this.captionsPadding,
        controlsContainer: Color = this.controlsContainer,
        controlsPadding: Dp = this.controlsPadding,
        gap: Dp = this.gap,
        timeStyle: TextStyle = this.timeStyle,
        timeColor: Color = this.timeColor,
        volumeWidth: Dp = this.volumeWidth,
        quietLevel: Float = this.quietLevel,
        seekStep: Duration = this.seekStep,
        playIcon: IconGraphic = this.playIcon,
        pauseIcon: IconGraphic = this.pauseIcon,
        loudIcon: IconGraphic = this.loudIcon,
        quietIcon: IconGraphic = this.quietIcon,
        mutedIcon: IconGraphic = this.mutedIcon,
        captionsIcon: IconGraphic = this.captionsIcon,
        captionsOffIcon: IconGraphic = this.captionsOffIcon,
        fullscreenIcon: IconGraphic = this.fullscreenIcon,
        exitFullscreenIcon: IconGraphic = this.exitFullscreenIcon,
        clockText: (time: Duration) -> String = this.clockText,
        videoLabel: String = this.videoLabel,
        playLabel: String = this.playLabel,
        pauseLabel: String = this.pauseLabel,
        seekLabel: String = this.seekLabel,
        timeText: (position: String, duration: String) -> String = this.timeText,
        muteLabel: String = this.muteLabel,
        unmuteLabel: String = this.unmuteLabel,
        volumeLabel: String = this.volumeLabel,
        speedLabel: String = this.speedLabel,
        rateText: (rate: Float) -> String = this.rateText,
        captionsLabel: String = this.captionsLabel,
        fullscreenLabel: String = this.fullscreenLabel,
        exitFullscreenLabel: String = this.exitFullscreenLabel,
    ): VideoPlayerStyle = VideoPlayerStyle(
        shape = shape,
        container = container,
        border = border,
        focusRing = focusRing,
        captionsPadding = captionsPadding,
        controlsContainer = controlsContainer,
        controlsPadding = controlsPadding,
        gap = gap,
        timeStyle = timeStyle,
        timeColor = timeColor,
        volumeWidth = volumeWidth,
        quietLevel = quietLevel,
        seekStep = seekStep,
        playIcon = playIcon,
        pauseIcon = pauseIcon,
        loudIcon = loudIcon,
        quietIcon = quietIcon,
        mutedIcon = mutedIcon,
        captionsIcon = captionsIcon,
        captionsOffIcon = captionsOffIcon,
        fullscreenIcon = fullscreenIcon,
        exitFullscreenIcon = exitFullscreenIcon,
        clockText = clockText,
        videoLabel = videoLabel,
        playLabel = playLabel,
        pauseLabel = pauseLabel,
        seekLabel = seekLabel,
        timeText = timeText,
        muteLabel = muteLabel,
        unmuteLabel = unmuteLabel,
        volumeLabel = volumeLabel,
        speedLabel = speedLabel,
        rateText = rateText,
        captionsLabel = captionsLabel,
        fullscreenLabel = fullscreenLabel,
        exitFullscreenLabel = exitFullscreenLabel,
    )

    override fun equals(other: Any?): Boolean = other is VideoPlayerStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoPlayerStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "focusRing=$focusRing, " +
        "captionsPadding=$captionsPadding, " +
        "controlsContainer=$controlsContainer, " +
        "controlsPadding=$controlsPadding, " +
        "gap=$gap, " +
        "timeStyle=$timeStyle, " +
        "timeColor=$timeColor, " +
        "volumeWidth=$volumeWidth, " +
        "quietLevel=$quietLevel, " +
        "seekStep=$seekStep, " +
        "playIcon=$playIcon, " +
        "pauseIcon=$pauseIcon, " +
        "loudIcon=$loudIcon, " +
        "quietIcon=$quietIcon, " +
        "mutedIcon=$mutedIcon, " +
        "captionsIcon=$captionsIcon, " +
        "captionsOffIcon=$captionsOffIcon, " +
        "fullscreenIcon=$fullscreenIcon, " +
        "exitFullscreenIcon=$exitFullscreenIcon, " +
        "clockText=$clockText, " +
        "videoLabel=$videoLabel, " +
        "playLabel=$playLabel, " +
        "pauseLabel=$pauseLabel, " +
        "seekLabel=$seekLabel, " +
        "timeText=$timeText, " +
        "muteLabel=$muteLabel, " +
        "unmuteLabel=$unmuteLabel, " +
        "volumeLabel=$volumeLabel, " +
        "speedLabel=$speedLabel, " +
        "rateText=$rateText, " +
        "captionsLabel=$captionsLabel, " +
        "fullscreenLabel=$fullscreenLabel, " +
        "exitFullscreenLabel=$exitFullscreenLabel)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        focusRing,
        captionsPadding,
        controlsContainer,
        controlsPadding,
        gap,
        timeStyle,
        timeColor,
        volumeWidth,
        quietLevel,
        seekStep,
        playIcon,
        pauseIcon,
        loudIcon,
        quietIcon,
        mutedIcon,
        captionsIcon,
        captionsOffIcon,
        fullscreenIcon,
        exitFullscreenIcon,
        clockText,
        videoLabel,
        playLabel,
        pauseLabel,
        seekLabel,
        timeText,
        muteLabel,
        unmuteLabel,
        volumeLabel,
        speedLabel,
        rateText,
        captionsLabel,
        fullscreenLabel,
        exitFullscreenLabel,
    )
}
