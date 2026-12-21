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

package com.davils.kiro.ui.ai.modelselector

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.dialog.DialogStyle
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [ModelSelector] and its [ModelSelectorTrigger].
 *
 * @property dialog the look of the dialog.
 * @property search the look of the search field.
 * @property listMaxHeight the greatest height of the list, which grows with the text; a longer list scrolls.
 * @property listGap the space between the rows of the list.
 * @property headingStyle the text style of the name of a group.
 * @property headingColor the color of the name of a group.
 * @property headingPadding the space above and below the name of a group and around the text shown when nothing
 * matches.
 * @property rowShape the shape of a row.
 * @property rowHeight the least height of a row, which grows with the text.
 * @property rowPadding the space between the side edges of a row and its content.
 * @property rowGap the space between the parts of a row.
 * @property rowHighlight the fill of the row that the arrow keys or the pointer are on.
 * @property textStyle the text style of the name of a model.
 * @property textColor the color of the name of a model.
 * @property descriptionStyle the text style of the description of a model.
 * @property descriptionColor the color of the description of a model.
 * @property checkIcon the mark at the end of the row of the chosen model.
 * @property checkColor the color of the mark.
 * @property iconSize the size of the mark, which grows with the text.
 * @property focusRing the ring around a row that holds the focus of the keyboard.
 * @property emptyStyle the text style of the text shown when no model matches the search.
 * @property emptyColor the color of the text shown when no model matches the search.
 * @property title the title of the dialog.
 * @property placeholder the text of the empty search field.
 * @property emptyText the text shown when no model matches the search.
 * @property results what a screen reader says about the number of models that match the search.
 * @property logoSize the size of the box of the logo of a model, which grows with the text.
 * @property trigger the look of the button that opens the dialog.
 * @property triggerIcon the icon at the end of the button that opens the dialog.
 * @since 1.0.0
 */
@Immutable
public class ModelSelectorStyle(
    public val dialog: DialogStyle,
    public val search: InputStyle,
    public val listMaxHeight: Dp,
    public val listGap: Dp,
    public val headingStyle: TextStyle,
    public val headingColor: Color,
    public val headingPadding: Dp,
    public val rowShape: Shape,
    public val rowHeight: Dp,
    public val rowPadding: Dp,
    public val rowGap: Dp,
    public val rowHighlight: Color,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val checkIcon: IconGraphic,
    public val checkColor: Color,
    public val iconSize: Dp,
    public val focusRing: Border,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
    public val title: String,
    public val placeholder: String,
    public val emptyText: String,
    public val results: (count: Int) -> String,
    public val logoSize: Dp,
    public val trigger: ButtonStyle,
    public val triggerIcon: IconGraphic,
) {
    /**
     * Returns a copy of this [ModelSelectorStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        dialog: DialogStyle = this.dialog,
        search: InputStyle = this.search,
        listMaxHeight: Dp = this.listMaxHeight,
        listGap: Dp = this.listGap,
        headingStyle: TextStyle = this.headingStyle,
        headingColor: Color = this.headingColor,
        headingPadding: Dp = this.headingPadding,
        rowShape: Shape = this.rowShape,
        rowHeight: Dp = this.rowHeight,
        rowPadding: Dp = this.rowPadding,
        rowGap: Dp = this.rowGap,
        rowHighlight: Color = this.rowHighlight,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        checkIcon: IconGraphic = this.checkIcon,
        checkColor: Color = this.checkColor,
        iconSize: Dp = this.iconSize,
        focusRing: Border = this.focusRing,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
        title: String = this.title,
        placeholder: String = this.placeholder,
        emptyText: String = this.emptyText,
        results: (count: Int) -> String = this.results,
        logoSize: Dp = this.logoSize,
        trigger: ButtonStyle = this.trigger,
        triggerIcon: IconGraphic = this.triggerIcon,
    ): ModelSelectorStyle = ModelSelectorStyle(
        dialog = dialog,
        search = search,
        listMaxHeight = listMaxHeight,
        listGap = listGap,
        headingStyle = headingStyle,
        headingColor = headingColor,
        headingPadding = headingPadding,
        rowShape = rowShape,
        rowHeight = rowHeight,
        rowPadding = rowPadding,
        rowGap = rowGap,
        rowHighlight = rowHighlight,
        textStyle = textStyle,
        textColor = textColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        checkIcon = checkIcon,
        checkColor = checkColor,
        iconSize = iconSize,
        focusRing = focusRing,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
        title = title,
        placeholder = placeholder,
        emptyText = emptyText,
        results = results,
        logoSize = logoSize,
        trigger = trigger,
        triggerIcon = triggerIcon,
    )

    override fun equals(other: Any?): Boolean = other is ModelSelectorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ModelSelectorStyle(" +
        "dialog=$dialog, " +
        "search=$search, " +
        "listMaxHeight=$listMaxHeight, " +
        "listGap=$listGap, " +
        "headingStyle=$headingStyle, " +
        "headingColor=$headingColor, " +
        "headingPadding=$headingPadding, " +
        "rowShape=$rowShape, " +
        "rowHeight=$rowHeight, " +
        "rowPadding=$rowPadding, " +
        "rowGap=$rowGap, " +
        "rowHighlight=$rowHighlight, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "checkIcon=$checkIcon, " +
        "checkColor=$checkColor, " +
        "iconSize=$iconSize, " +
        "focusRing=$focusRing, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor, " +
        "title=$title, " +
        "placeholder=$placeholder, " +
        "emptyText=$emptyText, " +
        "results=$results, " +
        "logoSize=$logoSize, " +
        "trigger=$trigger, " +
        "triggerIcon=$triggerIcon)"

    private fun values(): List<Any?> = listOf(
        dialog,
        search,
        listMaxHeight,
        listGap,
        headingStyle,
        headingColor,
        headingPadding,
        rowShape,
        rowHeight,
        rowPadding,
        rowGap,
        rowHighlight,
        textStyle,
        textColor,
        descriptionStyle,
        descriptionColor,
        checkIcon,
        checkColor,
        iconSize,
        focusRing,
        emptyStyle,
        emptyColor,
        title,
        placeholder,
        emptyText,
        results,
        logoSize,
        trigger,
        triggerIcon,
    )
}
