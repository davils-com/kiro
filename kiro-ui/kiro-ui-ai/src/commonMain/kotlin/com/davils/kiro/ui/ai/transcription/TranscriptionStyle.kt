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

package com.davils.kiro.ui.ai.transcription

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.scrollarea.ScrollAreaStyle
import com.davils.kiro.ui.core.state.StateValue
import kotlin.time.Duration

/**
 * The look and the texts of a [Transcription].
 *
 * @property maxHeight the most height of the transcript, beyond which it scrolls.
 * @property scrollArea the look of the scroll bar of the transcript.
 * @property rowShape the shape of a segment and of its focus outline.
 * @property rowHorizontalPadding the space at the start and the end of a segment.
 * @property rowVerticalPadding the space above and below the texts of a segment.
 * @property rowGap the space between the time and the text of a segment.
 * @property rowContainer the color behind a segment in each state.
 * @property activeContainer the color behind the segment at the current time.
 * @property colorAnimation how the color behind a segment changes.
 * @property timeStyle the text style of the time of a segment.
 * @property timeColor the color of the time of a segment.
 * @property timeWidth the least width of the time, which lines the texts up and grows with the text.
 * @property speakerStyle the text style of the speaker of a segment.
 * @property speakerColor the color of the speaker of a segment.
 * @property textStyle the text style of what was said.
 * @property textColor the color of what was said.
 * @property activeTextColor the color of what was said in the segment at the current time.
 * @property scrollAnimation how the transcript scrolls to the segment at the current time.
 * @property title the name of the transcript, which a screen reader says.
 * @property time writes the time of a segment.
 * @property seek the spoken name of the action of a segment, with its written time.
 * @since 1.0.0
 */
@Immutable
public class TranscriptionStyle(
    public val maxHeight: Dp,
    public val scrollArea: ScrollAreaStyle,
    public val rowShape: Shape,
    public val rowHorizontalPadding: Dp,
    public val rowVerticalPadding: Dp,
    public val rowGap: Dp,
    public val rowContainer: StateValue<Color>,
    public val activeContainer: Color,
    public val colorAnimation: AnimationSpec<Color>,
    public val timeStyle: TextStyle,
    public val timeColor: Color,
    public val timeWidth: Dp,
    public val speakerStyle: TextStyle,
    public val speakerColor: Color,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val activeTextColor: Color,
    public val scrollAnimation: AnimationSpec<Float>,
    public val title: String,
    public val time: (time: Duration) -> String,
    public val seek: (time: String) -> String,
) {
    /**
     * Returns a copy of this [TranscriptionStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        maxHeight: Dp = this.maxHeight,
        scrollArea: ScrollAreaStyle = this.scrollArea,
        rowShape: Shape = this.rowShape,
        rowHorizontalPadding: Dp = this.rowHorizontalPadding,
        rowVerticalPadding: Dp = this.rowVerticalPadding,
        rowGap: Dp = this.rowGap,
        rowContainer: StateValue<Color> = this.rowContainer,
        activeContainer: Color = this.activeContainer,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        timeStyle: TextStyle = this.timeStyle,
        timeColor: Color = this.timeColor,
        timeWidth: Dp = this.timeWidth,
        speakerStyle: TextStyle = this.speakerStyle,
        speakerColor: Color = this.speakerColor,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        activeTextColor: Color = this.activeTextColor,
        scrollAnimation: AnimationSpec<Float> = this.scrollAnimation,
        title: String = this.title,
        time: (time: Duration) -> String = this.time,
        seek: (time: String) -> String = this.seek,
    ): TranscriptionStyle = TranscriptionStyle(
        maxHeight = maxHeight,
        scrollArea = scrollArea,
        rowShape = rowShape,
        rowHorizontalPadding = rowHorizontalPadding,
        rowVerticalPadding = rowVerticalPadding,
        rowGap = rowGap,
        rowContainer = rowContainer,
        activeContainer = activeContainer,
        colorAnimation = colorAnimation,
        timeStyle = timeStyle,
        timeColor = timeColor,
        timeWidth = timeWidth,
        speakerStyle = speakerStyle,
        speakerColor = speakerColor,
        textStyle = textStyle,
        textColor = textColor,
        activeTextColor = activeTextColor,
        scrollAnimation = scrollAnimation,
        title = title,
        time = time,
        seek = seek,
    )

    override fun equals(other: Any?): Boolean = other is TranscriptionStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TranscriptionStyle(" +
        "maxHeight=$maxHeight, " +
        "scrollArea=$scrollArea, " +
        "rowShape=$rowShape, " +
        "rowHorizontalPadding=$rowHorizontalPadding, " +
        "rowVerticalPadding=$rowVerticalPadding, " +
        "rowGap=$rowGap, " +
        "rowContainer=$rowContainer, " +
        "activeContainer=$activeContainer, " +
        "colorAnimation=$colorAnimation, " +
        "timeStyle=$timeStyle, " +
        "timeColor=$timeColor, " +
        "timeWidth=$timeWidth, " +
        "speakerStyle=$speakerStyle, " +
        "speakerColor=$speakerColor, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "activeTextColor=$activeTextColor, " +
        "scrollAnimation=$scrollAnimation, " +
        "title=$title, " +
        "time=$time, " +
        "seek=$seek)"

    private fun values(): List<Any?> = listOf(
        maxHeight,
        scrollArea,
        rowShape,
        rowHorizontalPadding,
        rowVerticalPadding,
        rowGap,
        rowContainer,
        activeContainer,
        colorAnimation,
        timeStyle,
        timeColor,
        timeWidth,
        speakerStyle,
        speakerColor,
        textStyle,
        textColor,
        activeTextColor,
        scrollAnimation,
        title,
        time,
        seek,
    )
}
