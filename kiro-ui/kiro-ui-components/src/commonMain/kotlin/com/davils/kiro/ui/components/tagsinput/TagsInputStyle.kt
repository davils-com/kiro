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

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.input.InputTextStyle
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [TagsInput].
 *
 * @property height the minimum height of the field, which grows with its rows of tags.
 * @property shape the shape of the field.
 * @property colors the colors of the field, the typed text, the border and the focus ring in each state.
 * @property borderWidth the width of the border.
 * @property ringWidth the width of the focus ring.
 * @property horizontalPadding the space between the start and the end of the field and its content.
 * @property verticalPadding the space between the top and the bottom of the field and its content.
 * @property gap the space between two tags, between two rows of them, and between the tags and the input.
 * @property text the text style, placeholder color, cursor color and selection colors of the input.
 * @property inputPadding the space before and after the typed text.
 * @property inputMinWidth the width the input keeps on a row of tags before it moves to a row of its own.
 * @property tag the look of a tag.
 * @property clearButton the look of the button that removes every tag.
 * @property clearIcon the icon of the button that removes every tag.
 * @property clearLabel the spoken label of the button that removes every tag.
 * @property added the text that is announced after a tag was added.
 * @property removed the text that is announced after a tag was removed.
 * @property refused the text that is announced when what was typed is not taken as a tag.
 * @property cleared the text that is announced after every tag was removed at once.
 * @property disabledAlpha the opacity of a disabled field, from 0 to 1.
 * @property colorAnimation the animation of the colors when the state changes.
 * @since 1.0.0
 */
@Immutable
public class TagsInputStyle(
    public val height: Dp,
    public val shape: Shape,
    public val colors: StateColors,
    public val borderWidth: Dp,
    public val ringWidth: Dp,
    public val horizontalPadding: Dp,
    public val verticalPadding: Dp,
    public val gap: Dp,
    public val text: InputTextStyle,
    public val inputPadding: Dp,
    public val inputMinWidth: Dp,
    public val tag: TagsInputTagStyle,
    public val clearButton: ButtonStyle,
    public val clearIcon: IconGraphic,
    public val clearLabel: String,
    public val added: (tag: String) -> String,
    public val removed: (tag: String) -> String,
    public val refused: (tag: String) -> String,
    public val cleared: String,
    public val disabledAlpha: Float,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Returns a copy of this [TagsInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        shape: Shape = this.shape,
        colors: StateColors = this.colors,
        borderWidth: Dp = this.borderWidth,
        ringWidth: Dp = this.ringWidth,
        horizontalPadding: Dp = this.horizontalPadding,
        verticalPadding: Dp = this.verticalPadding,
        gap: Dp = this.gap,
        text: InputTextStyle = this.text,
        inputPadding: Dp = this.inputPadding,
        inputMinWidth: Dp = this.inputMinWidth,
        tag: TagsInputTagStyle = this.tag,
        clearButton: ButtonStyle = this.clearButton,
        clearIcon: IconGraphic = this.clearIcon,
        clearLabel: String = this.clearLabel,
        added: (tag: String) -> String = this.added,
        removed: (tag: String) -> String = this.removed,
        refused: (tag: String) -> String = this.refused,
        cleared: String = this.cleared,
        disabledAlpha: Float = this.disabledAlpha,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): TagsInputStyle = TagsInputStyle(
        height = height,
        shape = shape,
        colors = colors,
        borderWidth = borderWidth,
        ringWidth = ringWidth,
        horizontalPadding = horizontalPadding,
        verticalPadding = verticalPadding,
        gap = gap,
        text = text,
        inputPadding = inputPadding,
        inputMinWidth = inputMinWidth,
        tag = tag,
        clearButton = clearButton,
        clearIcon = clearIcon,
        clearLabel = clearLabel,
        added = added,
        removed = removed,
        refused = refused,
        cleared = cleared,
        disabledAlpha = disabledAlpha,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is TagsInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TagsInputStyle(" +
        "height=$height, " +
        "shape=$shape, " +
        "colors=$colors, " +
        "borderWidth=$borderWidth, " +
        "ringWidth=$ringWidth, " +
        "horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, " +
        "gap=$gap, " +
        "text=$text, " +
        "inputPadding=$inputPadding, " +
        "inputMinWidth=$inputMinWidth, " +
        "tag=$tag, " +
        "clearButton=$clearButton, " +
        "clearIcon=$clearIcon, " +
        "clearLabel=$clearLabel, " +
        "added=$added, " +
        "removed=$removed, " +
        "refused=$refused, " +
        "cleared=$cleared, " +
        "disabledAlpha=$disabledAlpha, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        height,
        shape,
        colors,
        borderWidth,
        ringWidth,
        horizontalPadding,
        verticalPadding,
        gap,
        text,
        inputPadding,
        inputMinWidth,
        tag,
        clearButton,
        clearIcon,
        clearLabel,
        added,
        removed,
        refused,
        cleared,
        disabledAlpha,
        colorAnimation,
    )
}
