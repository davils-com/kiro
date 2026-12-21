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

package com.davils.kiro.ui.ai.speechinput

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look, the motion and the texts of a [SpeechInput].
 *
 * @property idle the look of the button while it does not listen.
 * @property listening the look of the button while it listens.
 * @property processing the look of the button while the caller processes what was said.
 * @property micIcon the icon of the button while it does not listen.
 * @property stopIcon the icon of the button while it listens.
 * @property processingIcon the icon that turns while the caller processes what was said.
 * @property turnDuration how long the processing icon takes for one turn.
 * @property ringColor the color of the rings that pulse while the button listens.
 * @property ringCount how many rings pulse at once.
 * @property ringWidth the width of a ring as it leaves the button; it thins to nothing as the ring grows.
 * @property ringReach how far the rings grow, as a multiple of the radius of the button.
 * @property ringPeriod how long a ring takes from the button to its reach.
 * @property isAnimated whether the rings pulse and the processing icon turns; when not, a still ring marks that the
 * button listens.
 * @property startLabel the spoken name of the button while it does not listen.
 * @property stopLabel the spoken name of the button while it listens.
 * @property processingLabel the spoken name of the button while the caller processes what was said.
 * @property listeningText what a screen reader says when the button starts to listen.
 * @property processingText what a screen reader says when the processing starts.
 * @since 1.0.0
 */
@Immutable
public class SpeechInputStyle(
    public val idle: ButtonStyle,
    public val listening: ButtonStyle,
    public val processing: ButtonStyle,
    public val micIcon: IconGraphic,
    public val stopIcon: IconGraphic,
    public val processingIcon: IconGraphic,
    public val turnDuration: Duration,
    public val ringColor: Color,
    public val ringCount: Int,
    public val ringWidth: Dp,
    public val ringReach: Float,
    public val ringPeriod: Duration,
    public val isAnimated: Boolean,
    public val startLabel: String,
    public val stopLabel: String,
    public val processingLabel: String,
    public val listeningText: String,
    public val processingText: String,
) {
    /**
     * Returns a copy of this [SpeechInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        idle: ButtonStyle = this.idle,
        listening: ButtonStyle = this.listening,
        processing: ButtonStyle = this.processing,
        micIcon: IconGraphic = this.micIcon,
        stopIcon: IconGraphic = this.stopIcon,
        processingIcon: IconGraphic = this.processingIcon,
        turnDuration: Duration = this.turnDuration,
        ringColor: Color = this.ringColor,
        ringCount: Int = this.ringCount,
        ringWidth: Dp = this.ringWidth,
        ringReach: Float = this.ringReach,
        ringPeriod: Duration = this.ringPeriod,
        isAnimated: Boolean = this.isAnimated,
        startLabel: String = this.startLabel,
        stopLabel: String = this.stopLabel,
        processingLabel: String = this.processingLabel,
        listeningText: String = this.listeningText,
        processingText: String = this.processingText,
    ): SpeechInputStyle = SpeechInputStyle(
        idle = idle,
        listening = listening,
        processing = processing,
        micIcon = micIcon,
        stopIcon = stopIcon,
        processingIcon = processingIcon,
        turnDuration = turnDuration,
        ringColor = ringColor,
        ringCount = ringCount,
        ringWidth = ringWidth,
        ringReach = ringReach,
        ringPeriod = ringPeriod,
        isAnimated = isAnimated,
        startLabel = startLabel,
        stopLabel = stopLabel,
        processingLabel = processingLabel,
        listeningText = listeningText,
        processingText = processingText,
    )

    override fun equals(other: Any?): Boolean = other is SpeechInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SpeechInputStyle(" +
        "idle=$idle, " +
        "listening=$listening, " +
        "processing=$processing, " +
        "micIcon=$micIcon, " +
        "stopIcon=$stopIcon, " +
        "processingIcon=$processingIcon, " +
        "turnDuration=$turnDuration, " +
        "ringColor=$ringColor, " +
        "ringCount=$ringCount, " +
        "ringWidth=$ringWidth, " +
        "ringReach=$ringReach, " +
        "ringPeriod=$ringPeriod, " +
        "isAnimated=$isAnimated, " +
        "startLabel=$startLabel, " +
        "stopLabel=$stopLabel, " +
        "processingLabel=$processingLabel, " +
        "listeningText=$listeningText, " +
        "processingText=$processingText)"

    private fun values(): List<Any?> = listOf(
        idle,
        listening,
        processing,
        micIcon,
        stopIcon,
        processingIcon,
        turnDuration,
        ringColor,
        ringCount,
        ringWidth,
        ringReach,
        ringPeriod,
        isAnimated,
        startLabel,
        stopLabel,
        processingLabel,
        listeningText,
        processingText,
    )
}
