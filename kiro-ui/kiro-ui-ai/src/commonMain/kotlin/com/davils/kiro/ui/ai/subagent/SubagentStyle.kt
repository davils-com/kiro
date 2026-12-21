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

package com.davils.kiro.ui.ai.subagent

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of a [Subagent] in one [com.davils.kiro.ui.ai.RunState].
 *
 * @property disclosure the look of the header that shows or hides the work and of the motion of the work.
 * @property container the color of the card.
 * @property border the width and color of the border of the card.
 * @property shape the shape of the card.
 * @property padding the space between the border of the card and its content.
 * @property icon the icon at the start of the header.
 * @property iconSize the size of the icons of the header, which grows with the text.
 * @property nameStyle the text style of the name of the subagent.
 * @property taskStyle the text style of the task of the subagent.
 * @property taskColor the color of the task of the subagent.
 * @property stateLabel the text of the badge of the state.
 * @property stateIcon the icon of the badge of the state.
 * @property stateColor the color of the icon of the badge of the state.
 * @property stateSpin how long the icon of the state takes to turn once, or `null` for an icon that stands still.
 * @property stateBadge the look of the badge of the state.
 * @property line the width and color of the line at the start of the work.
 * @property indent the space in front of the line, which puts it below the middle of the icon.
 * @property linePadding the space between the line and the work.
 * @property workGap the space between the parts of the work.
 * @since 1.0.0
 */
@Immutable
public class SubagentStyle(
    public val disclosure: DisclosureStyle,
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val nameStyle: TextStyle,
    public val taskStyle: TextStyle,
    public val taskColor: Color,
    public val stateLabel: String,
    public val stateIcon: IconGraphic,
    public val stateColor: Color,
    public val stateSpin: Duration?,
    public val stateBadge: BadgeStyle,
    public val line: Border,
    public val indent: Dp,
    public val linePadding: Dp,
    public val workGap: Dp,
) {
    /**
     * Returns a copy of this [SubagentStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        nameStyle: TextStyle = this.nameStyle,
        taskStyle: TextStyle = this.taskStyle,
        taskColor: Color = this.taskColor,
        stateLabel: String = this.stateLabel,
        stateIcon: IconGraphic = this.stateIcon,
        stateColor: Color = this.stateColor,
        stateSpin: Duration? = this.stateSpin,
        stateBadge: BadgeStyle = this.stateBadge,
        line: Border = this.line,
        indent: Dp = this.indent,
        linePadding: Dp = this.linePadding,
        workGap: Dp = this.workGap,
    ): SubagentStyle = SubagentStyle(
        disclosure = disclosure,
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        icon = icon,
        iconSize = iconSize,
        nameStyle = nameStyle,
        taskStyle = taskStyle,
        taskColor = taskColor,
        stateLabel = stateLabel,
        stateIcon = stateIcon,
        stateColor = stateColor,
        stateSpin = stateSpin,
        stateBadge = stateBadge,
        line = line,
        indent = indent,
        linePadding = linePadding,
        workGap = workGap,
    )

    override fun equals(other: Any?): Boolean = other is SubagentStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SubagentStyle(" +
        "disclosure=$disclosure, " +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "nameStyle=$nameStyle, " +
        "taskStyle=$taskStyle, " +
        "taskColor=$taskColor, " +
        "stateLabel=$stateLabel, " +
        "stateIcon=$stateIcon, " +
        "stateColor=$stateColor, " +
        "stateSpin=${stateSpin ?: "none"}, " +
        "stateBadge=$stateBadge, " +
        "line=$line, " +
        "indent=$indent, " +
        "linePadding=$linePadding, " +
        "workGap=$workGap)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        container,
        border,
        shape,
        padding,
        icon,
        iconSize,
        nameStyle,
        taskStyle,
        taskColor,
        stateLabel,
        stateIcon,
        stateColor,
        stateSpin,
        stateBadge,
        line,
        indent,
        linePadding,
        workGap,
    )
}
