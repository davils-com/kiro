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

package com.davils.kiro.ui.ai.agent

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.accordion.AccordionStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [Agent].
 *
 * @property container the color of the card.
 * @property border the width and color of the border of the card.
 * @property shape the shape of the card.
 * @property padding the space between the border of the card and its content.
 * @property sectionGap the space between the parts of the card.
 * @property icon the icon in front of the name.
 * @property iconSize the size of the icon, which grows with the text.
 * @property headerGap the space between the icon, the name and the model.
 * @property nameStyle the text style of the name.
 * @property modelBadge the look of the badge of the model.
 * @property disclosure the look of the heading that shows or hides the instructions and of their motion.
 * @property instructionsLabel the heading above the instructions.
 * @property instructionsStyle the text style of the instructions.
 * @property instructionsColor the color of the instructions.
 * @property labelStyle the text style of the headings.
 * @property labelColor the color of the headings above the tools and the output.
 * @property labelGap the space between a heading and what it heads.
 * @property toolsLabel the heading above the tools.
 * @property outputLabel the heading above the schema of the answer.
 * @property accordion the look of the list of the tools.
 * @property toolNameStyle the text style of the name of a tool.
 * @property toolDescriptionStyle the text style of what a tool does.
 * @property toolDescriptionColor the color of what a tool does.
 * @property code the look of the schemas.
 * @since 1.0.0
 */
@Immutable
public class AgentStyle(
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val sectionGap: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val headerGap: Dp,
    public val nameStyle: TextStyle,
    public val modelBadge: BadgeStyle,
    public val disclosure: DisclosureStyle,
    public val instructionsLabel: String,
    public val instructionsStyle: TextStyle,
    public val instructionsColor: Color,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val labelGap: Dp,
    public val toolsLabel: String,
    public val outputLabel: String,
    public val accordion: AccordionStyle,
    public val toolNameStyle: TextStyle,
    public val toolDescriptionStyle: TextStyle,
    public val toolDescriptionColor: Color,
    public val code: CodeBlockStyle,
) {
    /**
     * Returns a copy of this [AgentStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        sectionGap: Dp = this.sectionGap,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        headerGap: Dp = this.headerGap,
        nameStyle: TextStyle = this.nameStyle,
        modelBadge: BadgeStyle = this.modelBadge,
        disclosure: DisclosureStyle = this.disclosure,
        instructionsLabel: String = this.instructionsLabel,
        instructionsStyle: TextStyle = this.instructionsStyle,
        instructionsColor: Color = this.instructionsColor,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        labelGap: Dp = this.labelGap,
        toolsLabel: String = this.toolsLabel,
        outputLabel: String = this.outputLabel,
        accordion: AccordionStyle = this.accordion,
        toolNameStyle: TextStyle = this.toolNameStyle,
        toolDescriptionStyle: TextStyle = this.toolDescriptionStyle,
        toolDescriptionColor: Color = this.toolDescriptionColor,
        code: CodeBlockStyle = this.code,
    ): AgentStyle = AgentStyle(
        container = container,
        border = border,
        shape = shape,
        padding = padding,
        sectionGap = sectionGap,
        icon = icon,
        iconSize = iconSize,
        headerGap = headerGap,
        nameStyle = nameStyle,
        modelBadge = modelBadge,
        disclosure = disclosure,
        instructionsLabel = instructionsLabel,
        instructionsStyle = instructionsStyle,
        instructionsColor = instructionsColor,
        labelStyle = labelStyle,
        labelColor = labelColor,
        labelGap = labelGap,
        toolsLabel = toolsLabel,
        outputLabel = outputLabel,
        accordion = accordion,
        toolNameStyle = toolNameStyle,
        toolDescriptionStyle = toolDescriptionStyle,
        toolDescriptionColor = toolDescriptionColor,
        code = code,
    )

    override fun equals(other: Any?): Boolean = other is AgentStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AgentStyle(" +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "sectionGap=$sectionGap, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "headerGap=$headerGap, " +
        "nameStyle=$nameStyle, " +
        "modelBadge=$modelBadge, " +
        "disclosure=$disclosure, " +
        "instructionsLabel=$instructionsLabel, " +
        "instructionsStyle=$instructionsStyle, " +
        "instructionsColor=$instructionsColor, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "labelGap=$labelGap, " +
        "toolsLabel=$toolsLabel, " +
        "outputLabel=$outputLabel, " +
        "accordion=$accordion, " +
        "toolNameStyle=$toolNameStyle, " +
        "toolDescriptionStyle=$toolDescriptionStyle, " +
        "toolDescriptionColor=$toolDescriptionColor, " +
        "code=$code)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        shape,
        padding,
        sectionGap,
        icon,
        iconSize,
        headerGap,
        nameStyle,
        modelBadge,
        disclosure,
        instructionsLabel,
        instructionsStyle,
        instructionsColor,
        labelStyle,
        labelColor,
        labelGap,
        toolsLabel,
        outputLabel,
        accordion,
        toolNameStyle,
        toolDescriptionStyle,
        toolDescriptionColor,
        code,
    )
}
