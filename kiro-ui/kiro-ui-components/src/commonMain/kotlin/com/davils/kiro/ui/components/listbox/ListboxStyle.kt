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

package com.davils.kiro.ui.components.listbox

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of a [Listbox].
 *
 * @property shape the shape of the listbox.
 * @property containerColor the color behind the options.
 * @property border the border around the listbox.
 * @property padding the space between the edge of the listbox and its options.
 * @property gap the space between two options, in a row and between two rows.
 * @property groupGap the space above the label of a group that is not the first.
 * @property groupLabelStyle the text style of the label of a group.
 * @property groupLabelColor the color of the label of a group.
 * @property optionHeight the minimum height of an option, which grows with the text.
 * @property optionPadding the space before and after the content of an option.
 * @property optionVerticalPadding the space above and below the content of an option.
 * @property optionShape the shape of the color behind an option and of its focus outline.
 * @property optionColor the color behind an option by its state; `selected` is a chosen option.
 * @property contentColor the color of the text and the icon of an option by its state.
 * @property contentGap the space between the icon, the texts, the shortcut and the indicator of an option.
 * @property iconSize the size of the icon and of the indicator of an option.
 * @property textStyle the text style of an option.
 * @property descriptionStyle the text style of the description of an option.
 * @property descriptionColor the color of the description of an option.
 * @property shortcutStyle the text style of the shortcut of an option.
 * @property shortcutColor the color of the shortcut of an option.
 * @property indicatorIcon the icon that marks a chosen option.
 * @property indicatorColor the color of the icon that marks a chosen option.
 * @property outline the outline around the option the keyboard is on.
 * @property emptyText the text shown while the listbox has no options.
 * @property emptyStyle the text style of the empty text.
 * @property emptyColor the color of the empty text.
 * @property typeaheadReset how long after a typed letter the next one starts a new search.
 * @property colorAnimation the animation of the colors between two states.
 * @property disabledAlpha the opacity of an option that cannot be chosen.
 * @since 1.0.0
 */
@Immutable
public class ListboxStyle(
    public val shape: Shape,
    public val containerColor: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val groupGap: Dp,
    public val groupLabelStyle: TextStyle,
    public val groupLabelColor: Color,
    public val optionHeight: Dp,
    public val optionPadding: Dp,
    public val optionVerticalPadding: Dp,
    public val optionShape: Shape,
    public val optionColor: StateValue<Color>,
    public val contentColor: StateValue<Color>,
    public val contentGap: Dp,
    public val iconSize: Dp,
    public val textStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val shortcutStyle: TextStyle,
    public val shortcutColor: Color,
    public val indicatorIcon: IconGraphic,
    public val indicatorColor: Color,
    public val outline: Border,
    public val emptyText: String,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
    public val typeaheadReset: Duration,
    public val colorAnimation: AnimationSpec<Color>,
    public val disabledAlpha: Float,
) {
    /**
     * Returns a copy of this [ListboxStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        containerColor: Color = this.containerColor,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        groupGap: Dp = this.groupGap,
        groupLabelStyle: TextStyle = this.groupLabelStyle,
        groupLabelColor: Color = this.groupLabelColor,
        optionHeight: Dp = this.optionHeight,
        optionPadding: Dp = this.optionPadding,
        optionVerticalPadding: Dp = this.optionVerticalPadding,
        optionShape: Shape = this.optionShape,
        optionColor: StateValue<Color> = this.optionColor,
        contentColor: StateValue<Color> = this.contentColor,
        contentGap: Dp = this.contentGap,
        iconSize: Dp = this.iconSize,
        textStyle: TextStyle = this.textStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        shortcutStyle: TextStyle = this.shortcutStyle,
        shortcutColor: Color = this.shortcutColor,
        indicatorIcon: IconGraphic = this.indicatorIcon,
        indicatorColor: Color = this.indicatorColor,
        outline: Border = this.outline,
        emptyText: String = this.emptyText,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
        typeaheadReset: Duration = this.typeaheadReset,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        disabledAlpha: Float = this.disabledAlpha,
    ): ListboxStyle = ListboxStyle(
        shape = shape,
        containerColor = containerColor,
        border = border,
        padding = padding,
        gap = gap,
        groupGap = groupGap,
        groupLabelStyle = groupLabelStyle,
        groupLabelColor = groupLabelColor,
        optionHeight = optionHeight,
        optionPadding = optionPadding,
        optionVerticalPadding = optionVerticalPadding,
        optionShape = optionShape,
        optionColor = optionColor,
        contentColor = contentColor,
        contentGap = contentGap,
        iconSize = iconSize,
        textStyle = textStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        shortcutStyle = shortcutStyle,
        shortcutColor = shortcutColor,
        indicatorIcon = indicatorIcon,
        indicatorColor = indicatorColor,
        outline = outline,
        emptyText = emptyText,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
        typeaheadReset = typeaheadReset,
        colorAnimation = colorAnimation,
        disabledAlpha = disabledAlpha,
    )

    override fun equals(other: Any?): Boolean = other is ListboxStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ListboxStyle(" +
        "shape=$shape, " +
        "containerColor=$containerColor, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "groupGap=$groupGap, " +
        "groupLabelStyle=$groupLabelStyle, " +
        "groupLabelColor=$groupLabelColor, " +
        "optionHeight=$optionHeight, " +
        "optionPadding=$optionPadding, " +
        "optionVerticalPadding=$optionVerticalPadding, " +
        "optionShape=$optionShape, " +
        "optionColor=$optionColor, " +
        "contentColor=$contentColor, " +
        "contentGap=$contentGap, " +
        "iconSize=$iconSize, " +
        "textStyle=$textStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "shortcutStyle=$shortcutStyle, " +
        "shortcutColor=$shortcutColor, " +
        "indicatorIcon=$indicatorIcon, " +
        "indicatorColor=$indicatorColor, " +
        "outline=$outline, " +
        "emptyText=$emptyText, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor, " +
        "typeaheadReset=$typeaheadReset, " +
        "colorAnimation=$colorAnimation, " +
        "disabledAlpha=$disabledAlpha)"

    private fun values(): List<Any?> = listOf(
        shape,
        containerColor,
        border,
        padding,
        gap,
        groupGap,
        groupLabelStyle,
        groupLabelColor,
        optionHeight,
        optionPadding,
        optionVerticalPadding,
        optionShape,
        optionColor,
        contentColor,
        contentGap,
        iconSize,
        textStyle,
        descriptionStyle,
        descriptionColor,
        shortcutStyle,
        shortcutColor,
        indicatorIcon,
        indicatorColor,
        outline,
        emptyText,
        emptyStyle,
        emptyColor,
        typeaheadReset,
        colorAnimation,
        disabledAlpha,
    )
}
