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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [Cursor].
 *
 * @property pointerSize the size of the drawn pointer.
 * @property pointerColor the color of the drawn pointer.
 * @property outlineColor the color of the outline of the drawn pointer.
 * @property outlineWidth the width of the outline of the drawn pointer.
 * @property hiddenScale the scale the cursor grows from when the pointer comes and shrinks to when it leaves.
 * @property pressedScale the scale of the drawn pointer while a button is pressed.
 * @property appearance the animation of the cursor when the pointer comes or leaves.
 * @property press the animation of the drawn pointer to and from its pressed scale.
 * @property trail the animation of the name tag and the message behind the pointer.
 * @property labelDistance the distance of the name tag from the tip of the pointer, to the right and down.
 * @property gap the space between the name tag and the message.
 * @property labelColor the color of the name tag.
 * @property labelContentColor the color of the text of the name tag.
 * @property labelTextStyle the text style of the name tag.
 * @property labelPadding the padding inside the name tag and the message.
 * @property labelShape the shape of the name tag.
 * @property messageColor the color of the message.
 * @property messageContentColor the color of the text of the message.
 * @property messageTextStyle the text style of the message.
 * @property messageBorder the border of the message.
 * @property messageShape the shape of the message.
 * @property messageWidth the widest the message grows before it wraps.
 * @since 1.0.0
 */
@Immutable
public class CursorStyle(
    public val pointerSize: Dp,
    public val pointerColor: Color,
    public val outlineColor: Color,
    public val outlineWidth: Dp,
    public val hiddenScale: Float,
    public val pressedScale: Float,
    public val appearance: AnimationSpec<Float>,
    public val press: AnimationSpec<Float>,
    public val trail: AnimationSpec<Offset>,
    public val labelDistance: Dp,
    public val gap: Dp,
    public val labelColor: Color,
    public val labelContentColor: Color,
    public val labelTextStyle: TextStyle,
    public val labelPadding: PaddingValues,
    public val labelShape: Shape,
    public val messageColor: Color,
    public val messageContentColor: Color,
    public val messageTextStyle: TextStyle,
    public val messageBorder: Border,
    public val messageShape: Shape,
    public val messageWidth: Dp,
) {
    /**
     * Returns a copy of this [CursorStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        pointerSize: Dp = this.pointerSize,
        pointerColor: Color = this.pointerColor,
        outlineColor: Color = this.outlineColor,
        outlineWidth: Dp = this.outlineWidth,
        hiddenScale: Float = this.hiddenScale,
        pressedScale: Float = this.pressedScale,
        appearance: AnimationSpec<Float> = this.appearance,
        press: AnimationSpec<Float> = this.press,
        trail: AnimationSpec<Offset> = this.trail,
        labelDistance: Dp = this.labelDistance,
        gap: Dp = this.gap,
        labelColor: Color = this.labelColor,
        labelContentColor: Color = this.labelContentColor,
        labelTextStyle: TextStyle = this.labelTextStyle,
        labelPadding: PaddingValues = this.labelPadding,
        labelShape: Shape = this.labelShape,
        messageColor: Color = this.messageColor,
        messageContentColor: Color = this.messageContentColor,
        messageTextStyle: TextStyle = this.messageTextStyle,
        messageBorder: Border = this.messageBorder,
        messageShape: Shape = this.messageShape,
        messageWidth: Dp = this.messageWidth,
    ): CursorStyle = CursorStyle(
        pointerSize = pointerSize,
        pointerColor = pointerColor,
        outlineColor = outlineColor,
        outlineWidth = outlineWidth,
        hiddenScale = hiddenScale,
        pressedScale = pressedScale,
        appearance = appearance,
        press = press,
        trail = trail,
        labelDistance = labelDistance,
        gap = gap,
        labelColor = labelColor,
        labelContentColor = labelContentColor,
        labelTextStyle = labelTextStyle,
        labelPadding = labelPadding,
        labelShape = labelShape,
        messageColor = messageColor,
        messageContentColor = messageContentColor,
        messageTextStyle = messageTextStyle,
        messageBorder = messageBorder,
        messageShape = messageShape,
        messageWidth = messageWidth,
    )

    override fun equals(other: Any?): Boolean = other is CursorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CursorStyle(" +
        "pointerSize=$pointerSize, " +
        "pointerColor=$pointerColor, " +
        "outlineColor=$outlineColor, " +
        "outlineWidth=$outlineWidth, " +
        "hiddenScale=$hiddenScale, " +
        "pressedScale=$pressedScale, " +
        "appearance=$appearance, " +
        "press=$press, " +
        "trail=$trail, " +
        "labelDistance=$labelDistance, " +
        "gap=$gap, " +
        "labelColor=$labelColor, " +
        "labelContentColor=$labelContentColor, " +
        "labelTextStyle=$labelTextStyle, " +
        "labelPadding=$labelPadding, " +
        "labelShape=$labelShape, " +
        "messageColor=$messageColor, " +
        "messageContentColor=$messageContentColor, " +
        "messageTextStyle=$messageTextStyle, " +
        "messageBorder=$messageBorder, " +
        "messageShape=$messageShape, " +
        "messageWidth=$messageWidth)"

    private fun values(): List<Any?> = listOf(
        pointerSize,
        pointerColor,
        outlineColor,
        outlineWidth,
        hiddenScale,
        pressedScale,
        appearance,
        press,
        trail,
        labelDistance,
        gap,
        labelColor,
        labelContentColor,
        labelTextStyle,
        labelPadding,
        labelShape,
        messageColor,
        messageContentColor,
        messageTextStyle,
        messageBorder,
        messageShape,
        messageWidth,
    )
}
