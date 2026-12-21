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

package com.davils.kiro.ui.code.stacktrace

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.core.style.Border

/**
 * The look and the texts of a [StackTrace].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property typeStyle the text style of the type of the error.
 * @property typeColor the color of the type of the error.
 * @property messageStyle the text style of the message of the error.
 * @property messageColor the color of the message of the error.
 * @property copyButton the icons, the labels and the timing of the button that copies the trace.
 * @property disclosure the look of the rows that show and hide the frames and the frames of libraries.
 * @property framesLabel writes the text of the row above the frames from their count.
 * @property libraryLabel writes the text of the row of folded frames of libraries from their count.
 * @property framesStyle the text style of the rows above the frames and the frames of libraries.
 * @property framesColor the color of the rows above the frames and the frames of libraries.
 * @property frame the look of a frame that can be pressed; its chevron is not shown.
 * @property functionStyle the text style of the function of a frame.
 * @property functionColor the color of the function of a frame of the application.
 * @property libraryColor the color of the function of a frame of a library.
 * @property locationStyle the text style of the file, the line and the column of a frame.
 * @property locationColor the color of the file, the line and the column of a frame.
 * @property frameGap the space between the function and the location of a frame.
 * @property frameIndent the space before the frames, which sets them in below their row.
 * @since 1.0.0
 */
@Immutable
public class StackTraceStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val typeStyle: TextStyle,
    public val typeColor: Color,
    public val messageStyle: TextStyle,
    public val messageColor: Color,
    public val copyButton: CodeBlockStyle,
    public val disclosure: DisclosureStyle,
    public val framesLabel: (count: Int) -> String,
    public val libraryLabel: (count: Int) -> String,
    public val framesStyle: TextStyle,
    public val framesColor: Color,
    public val frame: DisclosureStyle,
    public val functionStyle: TextStyle,
    public val functionColor: Color,
    public val libraryColor: Color,
    public val locationStyle: TextStyle,
    public val locationColor: Color,
    public val frameGap: Dp,
    public val frameIndent: Dp,
) {
    /**
     * Returns a copy of this [StackTraceStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        typeStyle: TextStyle = this.typeStyle,
        typeColor: Color = this.typeColor,
        messageStyle: TextStyle = this.messageStyle,
        messageColor: Color = this.messageColor,
        copyButton: CodeBlockStyle = this.copyButton,
        disclosure: DisclosureStyle = this.disclosure,
        framesLabel: (count: Int) -> String = this.framesLabel,
        libraryLabel: (count: Int) -> String = this.libraryLabel,
        framesStyle: TextStyle = this.framesStyle,
        framesColor: Color = this.framesColor,
        frame: DisclosureStyle = this.frame,
        functionStyle: TextStyle = this.functionStyle,
        functionColor: Color = this.functionColor,
        libraryColor: Color = this.libraryColor,
        locationStyle: TextStyle = this.locationStyle,
        locationColor: Color = this.locationColor,
        frameGap: Dp = this.frameGap,
        frameIndent: Dp = this.frameIndent,
    ): StackTraceStyle = StackTraceStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        typeStyle = typeStyle,
        typeColor = typeColor,
        messageStyle = messageStyle,
        messageColor = messageColor,
        copyButton = copyButton,
        disclosure = disclosure,
        framesLabel = framesLabel,
        libraryLabel = libraryLabel,
        framesStyle = framesStyle,
        framesColor = framesColor,
        frame = frame,
        functionStyle = functionStyle,
        functionColor = functionColor,
        libraryColor = libraryColor,
        locationStyle = locationStyle,
        locationColor = locationColor,
        frameGap = frameGap,
        frameIndent = frameIndent,
    )

    override fun equals(other: Any?): Boolean = other is StackTraceStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StackTraceStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "typeStyle=$typeStyle, " +
        "typeColor=$typeColor, " +
        "messageStyle=$messageStyle, " +
        "messageColor=$messageColor, " +
        "copyButton=$copyButton, " +
        "disclosure=$disclosure, " +
        "framesLabel=$framesLabel, " +
        "libraryLabel=$libraryLabel, " +
        "framesStyle=$framesStyle, " +
        "framesColor=$framesColor, " +
        "frame=$frame, " +
        "functionStyle=$functionStyle, " +
        "functionColor=$functionColor, " +
        "libraryColor=$libraryColor, " +
        "locationStyle=$locationStyle, " +
        "locationColor=$locationColor, " +
        "frameGap=$frameGap, " +
        "frameIndent=$frameIndent)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        typeStyle,
        typeColor,
        messageStyle,
        messageColor,
        copyButton,
        disclosure,
        framesLabel,
        libraryLabel,
        framesStyle,
        framesColor,
        frame,
        functionStyle,
        functionColor,
        libraryColor,
        locationStyle,
        locationColor,
        frameGap,
        frameIndent,
    )
}
