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

package com.davils.kiro.ui.ai.chainofthought

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [ChainOfThought].
 *
 * @property disclosure the look of the header that shows or hides the steps and of the motion of the list.
 * @property icon the icon at the start of the header.
 * @property iconSize the size of the icons of the header and of the steps, which grows with the text.
 * @property titleStyle the text style of the header.
 * @property title the text of the header.
 * @property doneIcon the icon of a step that is done.
 * @property activeIcon the icon of the step that goes on.
 * @property pendingIcon the icon of a step that has not started.
 * @property doneColor the color of the icon and the label of a step that is done.
 * @property activeColor the color of the icon and the label of the step that goes on.
 * @property pendingColor the color of the icon and the label of a step that has not started.
 * @property labelStyle the text style of the label of a step.
 * @property descriptionStyle the text style of the description of a step.
 * @property descriptionColor the color of the description of a step.
 * @property doneText the spoken state of a step that is done.
 * @property activeText the spoken state of the step that goes on.
 * @property pendingText the spoken state of a step that has not started.
 * @property resultBadge the look of the badge of a result.
 * @property resultGap the space between the badges of the results.
 * @property stepGap the space between two steps.
 * @property textGap the space between the icon of a step and its texts, and between the parts of its texts.
 * @property connector the width and color of the line that joins the icons of two steps.
 * @property connectorGap the space between an icon and the line that leaves it.
 * @since 1.0.0
 */
@Immutable
public class ChainOfThoughtStyle(
    public val disclosure: DisclosureStyle,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val titleStyle: TextStyle,
    public val title: String,
    public val doneIcon: IconGraphic,
    public val activeIcon: IconGraphic,
    public val pendingIcon: IconGraphic,
    public val doneColor: Color,
    public val activeColor: Color,
    public val pendingColor: Color,
    public val labelStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val doneText: String,
    public val activeText: String,
    public val pendingText: String,
    public val resultBadge: BadgeStyle,
    public val resultGap: Dp,
    public val stepGap: Dp,
    public val textGap: Dp,
    public val connector: Border,
    public val connectorGap: Dp,
) {
    /**
     * Returns a copy of this [ChainOfThoughtStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        titleStyle: TextStyle = this.titleStyle,
        title: String = this.title,
        doneIcon: IconGraphic = this.doneIcon,
        activeIcon: IconGraphic = this.activeIcon,
        pendingIcon: IconGraphic = this.pendingIcon,
        doneColor: Color = this.doneColor,
        activeColor: Color = this.activeColor,
        pendingColor: Color = this.pendingColor,
        labelStyle: TextStyle = this.labelStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        doneText: String = this.doneText,
        activeText: String = this.activeText,
        pendingText: String = this.pendingText,
        resultBadge: BadgeStyle = this.resultBadge,
        resultGap: Dp = this.resultGap,
        stepGap: Dp = this.stepGap,
        textGap: Dp = this.textGap,
        connector: Border = this.connector,
        connectorGap: Dp = this.connectorGap,
    ): ChainOfThoughtStyle = ChainOfThoughtStyle(
        disclosure = disclosure,
        icon = icon,
        iconSize = iconSize,
        titleStyle = titleStyle,
        title = title,
        doneIcon = doneIcon,
        activeIcon = activeIcon,
        pendingIcon = pendingIcon,
        doneColor = doneColor,
        activeColor = activeColor,
        pendingColor = pendingColor,
        labelStyle = labelStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        doneText = doneText,
        activeText = activeText,
        pendingText = pendingText,
        resultBadge = resultBadge,
        resultGap = resultGap,
        stepGap = stepGap,
        textGap = textGap,
        connector = connector,
        connectorGap = connectorGap,
    )

    override fun equals(other: Any?): Boolean = other is ChainOfThoughtStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ChainOfThoughtStyle(" +
        "disclosure=$disclosure, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "titleStyle=$titleStyle, " +
        "title=$title, " +
        "doneIcon=$doneIcon, " +
        "activeIcon=$activeIcon, " +
        "pendingIcon=$pendingIcon, " +
        "doneColor=$doneColor, " +
        "activeColor=$activeColor, " +
        "pendingColor=$pendingColor, " +
        "labelStyle=$labelStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "doneText=$doneText, " +
        "activeText=$activeText, " +
        "pendingText=$pendingText, " +
        "resultBadge=$resultBadge, " +
        "resultGap=$resultGap, " +
        "stepGap=$stepGap, " +
        "textGap=$textGap, " +
        "connector=$connector, " +
        "connectorGap=$connectorGap)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        icon,
        iconSize,
        titleStyle,
        title,
        doneIcon,
        activeIcon,
        pendingIcon,
        doneColor,
        activeColor,
        pendingColor,
        labelStyle,
        descriptionStyle,
        descriptionColor,
        doneText,
        activeText,
        pendingText,
        resultBadge,
        resultGap,
        stepGap,
        textGap,
        connector,
        connectorGap,
    )
}
