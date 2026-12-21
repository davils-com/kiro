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

package com.davils.kiro.ui.components.toggletooltip

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [ToggleTooltip].
 *
 * @property panel the panel the note is drawn on.
 * @property maxWidth the largest width of the note, which grows with the text.
 * @property gap the space between the children of the note.
 * @property textStyle the text style of the note.
 * @property trigger the look of the button that opens and closes the note.
 * @property icon the icon of the button.
 * @property label the spoken label of the button and the title of the note.
 * @since 1.0.0
 */
@Immutable
public class ToggleTooltipStyle(
    public val panel: PanelStyle,
    public val maxWidth: Dp,
    public val gap: Dp,
    public val textStyle: TextStyle,
    public val trigger: ButtonStyle,
    public val icon: IconGraphic,
    public val label: String,
) {
    /**
     * Returns a copy of this [ToggleTooltipStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        panel: PanelStyle = this.panel,
        maxWidth: Dp = this.maxWidth,
        gap: Dp = this.gap,
        textStyle: TextStyle = this.textStyle,
        trigger: ButtonStyle = this.trigger,
        icon: IconGraphic = this.icon,
        label: String = this.label,
    ): ToggleTooltipStyle = ToggleTooltipStyle(
        panel = panel,
        maxWidth = maxWidth,
        gap = gap,
        textStyle = textStyle,
        trigger = trigger,
        icon = icon,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is ToggleTooltipStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ToggleTooltipStyle(" +
        "panel=$panel, " +
        "maxWidth=$maxWidth, " +
        "gap=$gap, " +
        "textStyle=$textStyle, " +
        "trigger=$trigger, " +
        "icon=$icon, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        panel,
        maxWidth,
        gap,
        textStyle,
        trigger,
        icon,
        label,
    )
}
