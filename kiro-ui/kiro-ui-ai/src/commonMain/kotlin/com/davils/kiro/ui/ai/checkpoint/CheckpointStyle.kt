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

package com.davils.kiro.ui.ai.checkpoint

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Checkpoint].
 *
 * @property icon the icon at the start of the checkpoint.
 * @property iconSize the size of the icon, which grows with the text.
 * @property iconColor the color of the icon.
 * @property button the look of the button that restores the checkpoint.
 * @property separator the look of the line that fills the rest of the row.
 * @property gap the space between the parts of the row.
 * @property textStyle the text style of the label beside the button.
 * @property textColor the color of the label beside the button.
 * @property restoreLabel the text of the button that restores the checkpoint.
 * @property hint the tooltip of the button, which says what restoring does.
 * @since 1.0.0
 */
@Immutable
public class CheckpointStyle(
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val button: ButtonStyle,
    public val separator: SeparatorStyle,
    public val gap: Dp,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val restoreLabel: String,
    public val hint: String,
) {
    /**
     * Returns a copy of this [CheckpointStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        button: ButtonStyle = this.button,
        separator: SeparatorStyle = this.separator,
        gap: Dp = this.gap,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        restoreLabel: String = this.restoreLabel,
        hint: String = this.hint,
    ): CheckpointStyle = CheckpointStyle(
        icon = icon,
        iconSize = iconSize,
        iconColor = iconColor,
        button = button,
        separator = separator,
        gap = gap,
        textStyle = textStyle,
        textColor = textColor,
        restoreLabel = restoreLabel,
        hint = hint,
    )

    override fun equals(other: Any?): Boolean = other is CheckpointStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CheckpointStyle(" +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "button=$button, " +
        "separator=$separator, " +
        "gap=$gap, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "restoreLabel=$restoreLabel, " +
        "hint=$hint)"

    private fun values(): List<Any?> = listOf(
        icon,
        iconSize,
        iconColor,
        button,
        separator,
        gap,
        textStyle,
        textColor,
        restoreLabel,
        hint,
    )
}
