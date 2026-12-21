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

package com.davils.kiro.ui.ai.confirmation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Confirmation].
 *
 * @property container the color of the card.
 * @property border the width and color of the border of the card.
 * @property shape the shape of the card.
 * @property padding the space between the border of the card and its content.
 * @property gap the space between the parts of the card.
 * @property icon the icon in front of the heading.
 * @property iconSize the size of the icons, which grows with the text.
 * @property iconColor the color of the icon in front of the heading.
 * @property title the heading of the card.
 * @property titleStyle the text style of the heading.
 * @property requestStyle the text style of the request.
 * @property requestColor the color of the request.
 * @property approveLabel the text of the button that approves.
 * @property rejectLabel the text of the button that rejects.
 * @property approveButton the look of the button that approves.
 * @property rejectButton the look of the button that rejects.
 * @property actionGap the space between the two buttons.
 * @property approvedLabel the text shown once the request was approved.
 * @property rejectedLabel the text shown once the request was rejected.
 * @property approvedIcon the icon shown once the request was approved.
 * @property rejectedIcon the icon shown once the request was rejected.
 * @property approvedColor the color of the icon and the text once the request was approved.
 * @property rejectedColor the color of the icon and the text once the request was rejected.
 * @since 1.0.0
 */
@Immutable
public class ConfirmationStyle(
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val gap: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val title: String,
    public val titleStyle: TextStyle,
    public val requestStyle: TextStyle,
    public val requestColor: Color,
    public val approveLabel: String,
    public val rejectLabel: String,
    public val approveButton: ButtonStyle,
    public val rejectButton: ButtonStyle,
    public val actionGap: Dp,
    public val approvedLabel: String,
    public val rejectedLabel: String,
    public val approvedIcon: IconGraphic,
    public val rejectedIcon: IconGraphic,
    public val approvedColor: Color,
    public val rejectedColor: Color,
) {
    /**
     * Returns a copy of this [ConfirmationStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        title: String = this.title,
        titleStyle: TextStyle = this.titleStyle,
        requestStyle: TextStyle = this.requestStyle,
        requestColor: Color = this.requestColor,
        approveLabel: String = this.approveLabel,
        rejectLabel: String = this.rejectLabel,
        approveButton: ButtonStyle = this.approveButton,
        rejectButton: ButtonStyle = this.rejectButton,
        actionGap: Dp = this.actionGap,
        approvedLabel: String = this.approvedLabel,
        rejectedLabel: String = this.rejectedLabel,
        approvedIcon: IconGraphic = this.approvedIcon,
        rejectedIcon: IconGraphic = this.rejectedIcon,
        approvedColor: Color = this.approvedColor,
        rejectedColor: Color = this.rejectedColor,
    ): ConfirmationStyle = ConfirmationStyle(
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        gap = gap,
        icon = icon,
        iconSize = iconSize,
        iconColor = iconColor,
        title = title,
        titleStyle = titleStyle,
        requestStyle = requestStyle,
        requestColor = requestColor,
        approveLabel = approveLabel,
        rejectLabel = rejectLabel,
        approveButton = approveButton,
        rejectButton = rejectButton,
        actionGap = actionGap,
        approvedLabel = approvedLabel,
        rejectedLabel = rejectedLabel,
        approvedIcon = approvedIcon,
        rejectedIcon = rejectedIcon,
        approvedColor = approvedColor,
        rejectedColor = rejectedColor,
    )

    override fun equals(other: Any?): Boolean = other is ConfirmationStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ConfirmationStyle(" +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "title=$title, " +
        "titleStyle=$titleStyle, " +
        "requestStyle=$requestStyle, " +
        "requestColor=$requestColor, " +
        "approveLabel=$approveLabel, " +
        "rejectLabel=$rejectLabel, " +
        "approveButton=$approveButton, " +
        "rejectButton=$rejectButton, " +
        "actionGap=$actionGap, " +
        "approvedLabel=$approvedLabel, " +
        "rejectedLabel=$rejectedLabel, " +
        "approvedIcon=$approvedIcon, " +
        "rejectedIcon=$rejectedIcon, " +
        "approvedColor=$approvedColor, " +
        "rejectedColor=$rejectedColor)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        shape,
        padding,
        gap,
        icon,
        iconSize,
        iconColor,
        title,
        titleStyle,
        requestStyle,
        requestColor,
        approveLabel,
        rejectLabel,
        approveButton,
        rejectButton,
        actionGap,
        approvedLabel,
        rejectedLabel,
        approvedIcon,
        rejectedIcon,
        approvedColor,
        rejectedColor,
    )
}
