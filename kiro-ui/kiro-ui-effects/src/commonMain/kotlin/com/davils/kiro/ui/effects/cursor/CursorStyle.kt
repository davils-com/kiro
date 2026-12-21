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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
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
