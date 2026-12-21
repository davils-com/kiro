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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a tag of a [TagsInput] and of a [TagsInputTag].
 *
 * @property height the minimum height of the tag, which grows with the text, and the side of the square its remove
 * button fills.
 * @property startPadding the space between the start of the tag and its text.
 * @property shape the shape of the tag.
 * @property textStyle the text style of the tag.
 * @property container the color of the tag.
 * @property content the color of the text of the tag.
 * @property border the border of the tag.
 * @property highlightContainer the color of the tag while the keys highlight it.
 * @property highlightContent the color of the text and of the remove icon while the keys highlight the tag.
 * @property highlightBorder the border of the tag while the keys highlight it.
 * @property removeIcon the icon of the button that removes the tag.
 * @property removeIconSize the size of [removeIcon].
 * @property removeColor the color of [removeIcon] by the state of its button.
 * @property removeLabel the spoken label of the button that removes a tag.
 * @since 1.0.0
 */
@Immutable
public class TagsInputTagStyle(
    public val height: Dp,
    public val startPadding: Dp,
    public val shape: Shape,
    public val textStyle: TextStyle,
    public val container: Color,
    public val content: Color,
    public val border: Border,
    public val highlightContainer: Color,
    public val highlightContent: Color,
    public val highlightBorder: Border,
    public val removeIcon: IconGraphic,
    public val removeIconSize: Dp,
    public val removeColor: StateValue<Color>,
    public val removeLabel: (tag: String) -> String,
) {
    /**
     * Returns a copy of this [TagsInputTagStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        startPadding: Dp = this.startPadding,
        shape: Shape = this.shape,
        textStyle: TextStyle = this.textStyle,
        container: Color = this.container,
        content: Color = this.content,
        border: Border = this.border,
        highlightContainer: Color = this.highlightContainer,
        highlightContent: Color = this.highlightContent,
        highlightBorder: Border = this.highlightBorder,
        removeIcon: IconGraphic = this.removeIcon,
        removeIconSize: Dp = this.removeIconSize,
        removeColor: StateValue<Color> = this.removeColor,
        removeLabel: (tag: String) -> String = this.removeLabel,
    ): TagsInputTagStyle = TagsInputTagStyle(
        height = height,
        startPadding = startPadding,
        shape = shape,
        textStyle = textStyle,
        container = container,
        content = content,
        border = border,
        highlightContainer = highlightContainer,
        highlightContent = highlightContent,
        highlightBorder = highlightBorder,
        removeIcon = removeIcon,
        removeIconSize = removeIconSize,
        removeColor = removeColor,
        removeLabel = removeLabel,
    )

    override fun equals(other: Any?): Boolean = other is TagsInputTagStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TagsInputTagStyle(" +
        "height=$height, " +
        "startPadding=$startPadding, " +
        "shape=$shape, " +
        "textStyle=$textStyle, " +
        "container=$container, " +
        "content=$content, " +
        "border=$border, " +
        "highlightContainer=$highlightContainer, " +
        "highlightContent=$highlightContent, " +
        "highlightBorder=$highlightBorder, " +
        "removeIcon=$removeIcon, " +
        "removeIconSize=$removeIconSize, " +
        "removeColor=$removeColor, " +
        "removeLabel=$removeLabel)"

    private fun values(): List<Any?> = listOf(
        height,
        startPadding,
        shape,
        textStyle,
        container,
        content,
        border,
        highlightContainer,
        highlightContent,
        highlightBorder,
        removeIcon,
        removeIconSize,
        removeColor,
        removeLabel,
    )
}
