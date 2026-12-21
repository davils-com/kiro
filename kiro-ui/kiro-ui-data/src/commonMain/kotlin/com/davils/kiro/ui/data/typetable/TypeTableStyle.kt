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

package com.davils.kiro.ui.data.typetable

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the motion and the texts of a [TypeTable].
 *
 * @property shape the shape of the table.
 * @property container the color behind the rows.
 * @property border the border around the table.
 * @property divider the line between two rows; a width of zero shows none.
 * @property headStyle the text style of the headings of the columns.
 * @property headColor the color of the headings of the columns.
 * @property headContainer the color behind the headings of the columns.
 * @property nameHeader the heading of the column with the names.
 * @property typeHeader the heading of the column with the types.
 * @property rowHeight the minimum height of a row, which grows with the text.
 * @property rowPadding the space before and after the content of a row.
 * @property columnGap the space between the columns of a row.
 * @property nameFraction the share of the width of a row that the column with the names takes.
 * @property nameStyle the text style of a name.
 * @property nameColor the color of a name.
 * @property typeStyle the text style of a type in a row.
 * @property typeColor the color of a type in a row.
 * @property requiredMark the mark behind the name of an entry that must be given.
 * @property requiredColor the color of the mark of an entry that must be given.
 * @property requiredLabel the spoken text of the mark of an entry that must be given.
 * @property hoverColor the color behind a row while the pointer is over it.
 * @property colorAnimation the animation of the color behind a row.
 * @property focusShape the shape of the focus outline of a row.
 * @property indicatorIcon the icon at the end of a row that shows whether it is open.
 * @property indicatorSize the size of the icon at the end of a row.
 * @property indicatorColor the color of the icon at the end of a row.
 * @property indicatorTurn the angle in degrees by which the icon of an open row is turned.
 * @property indicatorAnimation the animation of the turn of the icon.
 * @property detailsPadding the space around the details of an open row.
 * @property detailsGap the space between the parts of the details.
 * @property detailsContainer the color behind the details of an open row.
 * @property descriptionStyle the text style of the description of an entry.
 * @property descriptionColor the color of the description of an entry.
 * @property labelStyle the text style of the labels in the details, such as the one of the default.
 * @property labelColor the color of the labels in the details.
 * @property labelWidth the least width of the column of the labels in the details.
 * @property labelFraction the largest share of the width of the details that the column of the labels takes.
 * @property valueStyle the text style of the values in the details: the type, the default and the names of parameters.
 * @property valueColor the color of the values in the details.
 * @property typeLabel the label of the whole type in the details.
 * @property defaultLabel the label of the default in the details.
 * @property parametersLabel the label of the parameters in the details.
 * @property returnsLabel the label of what a function returns in the details.
 * @property enter how the details of a row appear.
 * @property exit how the details of a row disappear.
 * @since 1.0.0
 */
@Immutable
public class TypeTableStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val divider: Border,
    public val headStyle: TextStyle,
    public val headColor: Color,
    public val headContainer: Color,
    public val nameHeader: String,
    public val typeHeader: String,
    public val rowHeight: Dp,
    public val rowPadding: Dp,
    public val columnGap: Dp,
    public val nameFraction: Float,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val typeStyle: TextStyle,
    public val typeColor: Color,
    public val requiredMark: String,
    public val requiredColor: Color,
    public val requiredLabel: String,
    public val hoverColor: Color,
    public val colorAnimation: AnimationSpec<Color>,
    public val focusShape: Shape,
    public val indicatorIcon: IconGraphic,
    public val indicatorSize: Dp,
    public val indicatorColor: Color,
    public val indicatorTurn: Float,
    public val indicatorAnimation: AnimationSpec<Float>,
    public val detailsPadding: Dp,
    public val detailsGap: Dp,
    public val detailsContainer: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val labelWidth: Dp,
    public val labelFraction: Float,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val typeLabel: String,
    public val defaultLabel: String,
    public val parametersLabel: String,
    public val returnsLabel: String,
    public val enter: EnterTransition,
    public val exit: ExitTransition,
) {
    /**
     * Returns a copy of this [TypeTableStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        divider: Border = this.divider,
        headStyle: TextStyle = this.headStyle,
        headColor: Color = this.headColor,
        headContainer: Color = this.headContainer,
        nameHeader: String = this.nameHeader,
        typeHeader: String = this.typeHeader,
        rowHeight: Dp = this.rowHeight,
        rowPadding: Dp = this.rowPadding,
        columnGap: Dp = this.columnGap,
        nameFraction: Float = this.nameFraction,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        typeStyle: TextStyle = this.typeStyle,
        typeColor: Color = this.typeColor,
        requiredMark: String = this.requiredMark,
        requiredColor: Color = this.requiredColor,
        requiredLabel: String = this.requiredLabel,
        hoverColor: Color = this.hoverColor,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        focusShape: Shape = this.focusShape,
        indicatorIcon: IconGraphic = this.indicatorIcon,
        indicatorSize: Dp = this.indicatorSize,
        indicatorColor: Color = this.indicatorColor,
        indicatorTurn: Float = this.indicatorTurn,
        indicatorAnimation: AnimationSpec<Float> = this.indicatorAnimation,
        detailsPadding: Dp = this.detailsPadding,
        detailsGap: Dp = this.detailsGap,
        detailsContainer: Color = this.detailsContainer,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        labelWidth: Dp = this.labelWidth,
        labelFraction: Float = this.labelFraction,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        typeLabel: String = this.typeLabel,
        defaultLabel: String = this.defaultLabel,
        parametersLabel: String = this.parametersLabel,
        returnsLabel: String = this.returnsLabel,
        enter: EnterTransition = this.enter,
        exit: ExitTransition = this.exit,
    ): TypeTableStyle = TypeTableStyle(
        shape = shape,
        container = container,
        border = border,
        divider = divider,
        headStyle = headStyle,
        headColor = headColor,
        headContainer = headContainer,
        nameHeader = nameHeader,
        typeHeader = typeHeader,
        rowHeight = rowHeight,
        rowPadding = rowPadding,
        columnGap = columnGap,
        nameFraction = nameFraction,
        nameStyle = nameStyle,
        nameColor = nameColor,
        typeStyle = typeStyle,
        typeColor = typeColor,
        requiredMark = requiredMark,
        requiredColor = requiredColor,
        requiredLabel = requiredLabel,
        hoverColor = hoverColor,
        colorAnimation = colorAnimation,
        focusShape = focusShape,
        indicatorIcon = indicatorIcon,
        indicatorSize = indicatorSize,
        indicatorColor = indicatorColor,
        indicatorTurn = indicatorTurn,
        indicatorAnimation = indicatorAnimation,
        detailsPadding = detailsPadding,
        detailsGap = detailsGap,
        detailsContainer = detailsContainer,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        labelStyle = labelStyle,
        labelColor = labelColor,
        labelWidth = labelWidth,
        labelFraction = labelFraction,
        valueStyle = valueStyle,
        valueColor = valueColor,
        typeLabel = typeLabel,
        defaultLabel = defaultLabel,
        parametersLabel = parametersLabel,
        returnsLabel = returnsLabel,
        enter = enter,
        exit = exit,
    )

    override fun equals(other: Any?): Boolean = other is TypeTableStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TypeTableStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "divider=$divider, " +
        "headStyle=$headStyle, " +
        "headColor=$headColor, " +
        "headContainer=$headContainer, " +
        "nameHeader=$nameHeader, " +
        "typeHeader=$typeHeader, " +
        "rowHeight=$rowHeight, " +
        "rowPadding=$rowPadding, " +
        "columnGap=$columnGap, " +
        "nameFraction=$nameFraction, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "typeStyle=$typeStyle, " +
        "typeColor=$typeColor, " +
        "requiredMark=$requiredMark, " +
        "requiredColor=$requiredColor, " +
        "requiredLabel=$requiredLabel, " +
        "hoverColor=$hoverColor, " +
        "colorAnimation=$colorAnimation, " +
        "focusShape=$focusShape, " +
        "indicatorIcon=$indicatorIcon, " +
        "indicatorSize=$indicatorSize, " +
        "indicatorColor=$indicatorColor, " +
        "indicatorTurn=$indicatorTurn, " +
        "indicatorAnimation=$indicatorAnimation, " +
        "detailsPadding=$detailsPadding, " +
        "detailsGap=$detailsGap, " +
        "detailsContainer=$detailsContainer, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "labelWidth=$labelWidth, " +
        "labelFraction=$labelFraction, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "typeLabel=$typeLabel, " +
        "defaultLabel=$defaultLabel, " +
        "parametersLabel=$parametersLabel, " +
        "returnsLabel=$returnsLabel, " +
        "enter=$enter, " +
        "exit=$exit)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        divider,
        headStyle,
        headColor,
        headContainer,
        nameHeader,
        typeHeader,
        rowHeight,
        rowPadding,
        columnGap,
        nameFraction,
        nameStyle,
        nameColor,
        typeStyle,
        typeColor,
        requiredMark,
        requiredColor,
        requiredLabel,
        hoverColor,
        colorAnimation,
        focusShape,
        indicatorIcon,
        indicatorSize,
        indicatorColor,
        indicatorTurn,
        indicatorAnimation,
        detailsPadding,
        detailsGap,
        detailsContainer,
        descriptionStyle,
        descriptionColor,
        labelStyle,
        labelColor,
        labelWidth,
        labelFraction,
        valueStyle,
        valueColor,
        typeLabel,
        defaultLabel,
        parametersLabel,
        returnsLabel,
        enter,
        exit,
    )
}
