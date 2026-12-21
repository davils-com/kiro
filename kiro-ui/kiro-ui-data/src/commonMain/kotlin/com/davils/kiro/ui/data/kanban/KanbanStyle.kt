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

package com.davils.kiro.ui.data.kanban

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors

/**
 * The look and the texts of a [Kanban] board.
 *
 * @property gap the space between two columns.
 * @property columnWidth the width of a column.
 * @property columnMinHeight the least height of the cards of a column, so that an empty column can take a card.
 * @property columnPadding the space between the edge of a column and its content.
 * @property columnShape the shape of a column.
 * @property columnContainer the color behind a column.
 * @property columnBorder the border of a column; a width of zero shows none.
 * @property headerStyle the text style of the title of a column.
 * @property headerColor the color of the title of a column.
 * @property countStyle the text style of the number of cards beside the title of a column.
 * @property countColor the color of the number of cards beside the title of a column.
 * @property headerGap the space between the header of a column and its cards.
 * @property cardGap the space between two cards.
 * @property cardPadding the space between the edge of a card and its content.
 * @property cardShape the shape of a card.
 * @property cardColors the colors of a card by its state: its container, its content and its border.
 * @property cardBorderWidth the width of the border of a card.
 * @property colorAnimation the animation of the colors of a card.
 * @property pickedBorder the border of a card that is picked up or dragged.
 * @property titleStyle the text style of the title of a card.
 * @property titleColor the color of the title of a card.
 * @property descriptionStyle the text style of the description of a card.
 * @property descriptionColor the color of the description of a card.
 * @property contentGap the space between the title and the description of a card.
 * @property markerColor the color of the line that shows where a moved card will land.
 * @property markerWidth the width of the line that shows where a moved card will land.
 * @property emptyStyle the text style of the text in a column without cards.
 * @property emptyColor the color of the text in a column without cards.
 * @property emptyText the text in a column without cards.
 * @property moveUpLabel the spoken name of the action that moves a card one place up.
 * @property moveDownLabel the spoken name of the action that moves a card one place down.
 * @property movePreviousLabel the spoken name of the action that moves a card to the column before.
 * @property moveNextLabel the spoken name of the action that moves a card to the column after.
 * @property countText the spoken number of cards in a column.
 * @property positionText the spoken place of a card: its column, its position from one and the number of cards there.
 * @property pickedText what is said when a card is picked up with the keys, with its place.
 * @property droppedText what is said when a card is dropped, with its new place.
 * @property cancelledText what is said when a move is cancelled.
 * @since 1.0.0
 */
@Immutable
public class KanbanStyle(
    public val gap: Dp,
    public val columnWidth: Dp,
    public val columnMinHeight: Dp,
    public val columnPadding: Dp,
    public val columnShape: Shape,
    public val columnContainer: Color,
    public val columnBorder: Border,
    public val headerStyle: TextStyle,
    public val headerColor: Color,
    public val countStyle: TextStyle,
    public val countColor: Color,
    public val headerGap: Dp,
    public val cardGap: Dp,
    public val cardPadding: Dp,
    public val cardShape: Shape,
    public val cardColors: StateColors,
    public val cardBorderWidth: Dp,
    public val colorAnimation: AnimationSpec<Color>,
    public val pickedBorder: Border,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val contentGap: Dp,
    public val markerColor: Color,
    public val markerWidth: Dp,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
    public val emptyText: String,
    public val moveUpLabel: String,
    public val moveDownLabel: String,
    public val movePreviousLabel: String,
    public val moveNextLabel: String,
    public val countText: (count: Int) -> String,
    public val positionText: (column: String, position: Int, count: Int) -> String,
    public val pickedText: (card: String, column: String, position: Int, count: Int) -> String,
    public val droppedText: (card: String, column: String, position: Int, count: Int) -> String,
    public val cancelledText: (card: String, column: String) -> String,
) {
    /**
     * Returns a copy of this [KanbanStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        columnWidth: Dp = this.columnWidth,
        columnMinHeight: Dp = this.columnMinHeight,
        columnPadding: Dp = this.columnPadding,
        columnShape: Shape = this.columnShape,
        columnContainer: Color = this.columnContainer,
        columnBorder: Border = this.columnBorder,
        headerStyle: TextStyle = this.headerStyle,
        headerColor: Color = this.headerColor,
        countStyle: TextStyle = this.countStyle,
        countColor: Color = this.countColor,
        headerGap: Dp = this.headerGap,
        cardGap: Dp = this.cardGap,
        cardPadding: Dp = this.cardPadding,
        cardShape: Shape = this.cardShape,
        cardColors: StateColors = this.cardColors,
        cardBorderWidth: Dp = this.cardBorderWidth,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        pickedBorder: Border = this.pickedBorder,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        contentGap: Dp = this.contentGap,
        markerColor: Color = this.markerColor,
        markerWidth: Dp = this.markerWidth,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
        emptyText: String = this.emptyText,
        moveUpLabel: String = this.moveUpLabel,
        moveDownLabel: String = this.moveDownLabel,
        movePreviousLabel: String = this.movePreviousLabel,
        moveNextLabel: String = this.moveNextLabel,
        countText: (count: Int) -> String = this.countText,
        positionText: (column: String, position: Int, count: Int) -> String = this.positionText,
        pickedText: (card: String, column: String, position: Int, count: Int) -> String = this.pickedText,
        droppedText: (card: String, column: String, position: Int, count: Int) -> String = this.droppedText,
        cancelledText: (card: String, column: String) -> String = this.cancelledText,
    ): KanbanStyle = KanbanStyle(
        gap = gap,
        columnWidth = columnWidth,
        columnMinHeight = columnMinHeight,
        columnPadding = columnPadding,
        columnShape = columnShape,
        columnContainer = columnContainer,
        columnBorder = columnBorder,
        headerStyle = headerStyle,
        headerColor = headerColor,
        countStyle = countStyle,
        countColor = countColor,
        headerGap = headerGap,
        cardGap = cardGap,
        cardPadding = cardPadding,
        cardShape = cardShape,
        cardColors = cardColors,
        cardBorderWidth = cardBorderWidth,
        colorAnimation = colorAnimation,
        pickedBorder = pickedBorder,
        titleStyle = titleStyle,
        titleColor = titleColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        contentGap = contentGap,
        markerColor = markerColor,
        markerWidth = markerWidth,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
        emptyText = emptyText,
        moveUpLabel = moveUpLabel,
        moveDownLabel = moveDownLabel,
        movePreviousLabel = movePreviousLabel,
        moveNextLabel = moveNextLabel,
        countText = countText,
        positionText = positionText,
        pickedText = pickedText,
        droppedText = droppedText,
        cancelledText = cancelledText,
    )

    override fun equals(other: Any?): Boolean = other is KanbanStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "KanbanStyle(" +
        "gap=$gap, " +
        "columnWidth=$columnWidth, " +
        "columnMinHeight=$columnMinHeight, " +
        "columnPadding=$columnPadding, " +
        "columnShape=$columnShape, " +
        "columnContainer=$columnContainer, " +
        "columnBorder=$columnBorder, " +
        "headerStyle=$headerStyle, " +
        "headerColor=$headerColor, " +
        "countStyle=$countStyle, " +
        "countColor=$countColor, " +
        "headerGap=$headerGap, " +
        "cardGap=$cardGap, " +
        "cardPadding=$cardPadding, " +
        "cardShape=$cardShape, " +
        "cardColors=$cardColors, " +
        "cardBorderWidth=$cardBorderWidth, " +
        "colorAnimation=$colorAnimation, " +
        "pickedBorder=$pickedBorder, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "contentGap=$contentGap, " +
        "markerColor=$markerColor, " +
        "markerWidth=$markerWidth, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor, " +
        "emptyText=$emptyText, " +
        "moveUpLabel=$moveUpLabel, " +
        "moveDownLabel=$moveDownLabel, " +
        "movePreviousLabel=$movePreviousLabel, " +
        "moveNextLabel=$moveNextLabel, " +
        "countText=$countText, " +
        "positionText=$positionText, " +
        "pickedText=$pickedText, " +
        "droppedText=$droppedText, " +
        "cancelledText=$cancelledText)"

    private fun values(): List<Any?> = listOf(
        gap,
        columnWidth,
        columnMinHeight,
        columnPadding,
        columnShape,
        columnContainer,
        columnBorder,
        headerStyle,
        headerColor,
        countStyle,
        countColor,
        headerGap,
        cardGap,
        cardPadding,
        cardShape,
        cardColors,
        cardBorderWidth,
        colorAnimation,
        pickedBorder,
        titleStyle,
        titleColor,
        descriptionStyle,
        descriptionColor,
        contentGap,
        markerColor,
        markerWidth,
        emptyStyle,
        emptyColor,
        emptyText,
        moveUpLabel,
        moveDownLabel,
        movePreviousLabel,
        moveNextLabel,
        countText,
        positionText,
        pickedText,
        droppedText,
        cancelledText,
    )
}
