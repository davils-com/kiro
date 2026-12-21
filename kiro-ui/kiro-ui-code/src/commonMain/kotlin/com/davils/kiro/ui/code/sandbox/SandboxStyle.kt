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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.components.tabs.TabsStyle
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.style.Border

/**
 * The look and the texts of a [Sandbox].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property disclosure the look of the header, which shows and hides the code and the output.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property badge the look of the badge of the state, which takes its colors from the tone of the state.
 * @property statusTone picks the colors of the badge of a state.
 * @property statusLabel writes the name of a state.
 * @property tabs the look of the tabs of the code and the output.
 * @property codeLabel the label of the tab of the code.
 * @property outputLabel the label of the tab of the output.
 * @property code the look of the code and of the button that copies it.
 * @property emptyLabel the text of the default output, which shows that there is no output yet.
 * @property emptyStyle the text style of the default output.
 * @property emptyColor the color of the default output.
 * @since 1.0.0
 */
@Immutable
public class SandboxStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val disclosure: DisclosureStyle,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val badge: BadgeStyle,
    public val statusTone: (status: SandboxStatus) -> StatusColor,
    public val statusLabel: (status: SandboxStatus) -> String,
    public val tabs: TabsStyle,
    public val codeLabel: String,
    public val outputLabel: String,
    public val code: CodeBlockStyle,
    public val emptyLabel: String,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
) {
    /**
     * Returns a copy of this [SandboxStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        disclosure: DisclosureStyle = this.disclosure,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        badge: BadgeStyle = this.badge,
        statusTone: (status: SandboxStatus) -> StatusColor = this.statusTone,
        statusLabel: (status: SandboxStatus) -> String = this.statusLabel,
        tabs: TabsStyle = this.tabs,
        codeLabel: String = this.codeLabel,
        outputLabel: String = this.outputLabel,
        code: CodeBlockStyle = this.code,
        emptyLabel: String = this.emptyLabel,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
    ): SandboxStyle = SandboxStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        disclosure = disclosure,
        titleStyle = titleStyle,
        titleColor = titleColor,
        badge = badge,
        statusTone = statusTone,
        statusLabel = statusLabel,
        tabs = tabs,
        codeLabel = codeLabel,
        outputLabel = outputLabel,
        code = code,
        emptyLabel = emptyLabel,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
    )

    override fun equals(other: Any?): Boolean = other is SandboxStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SandboxStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "disclosure=$disclosure, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "badge=$badge, " +
        "statusTone=$statusTone, " +
        "statusLabel=$statusLabel, " +
        "tabs=$tabs, " +
        "codeLabel=$codeLabel, " +
        "outputLabel=$outputLabel, " +
        "code=$code, " +
        "emptyLabel=$emptyLabel, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        disclosure,
        titleStyle,
        titleColor,
        badge,
        statusTone,
        statusLabel,
        tabs,
        codeLabel,
        outputLabel,
        code,
        emptyLabel,
        emptyStyle,
        emptyColor,
    )
}
