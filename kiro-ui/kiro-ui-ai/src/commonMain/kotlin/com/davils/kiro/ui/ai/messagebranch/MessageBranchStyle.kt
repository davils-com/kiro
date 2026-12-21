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

package com.davils.kiro.ui.ai.messagebranch

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [MessageBranch] and its [MessageBranchSelector].
 *
 * @property button the look of the buttons that step to the previous and the next version.
 * @property previousIcon the icon of the button that steps to the previous version, mirrored from right to left.
 * @property nextIcon the icon of the button that steps to the next version, mirrored from right to left.
 * @property gap the space between the buttons and the position.
 * @property contentGap the space between the shown version and the selector below it.
 * @property textStyle the text style of the position.
 * @property textColor the color of the position.
 * @property previousLabel the spoken label of the button that steps to the previous version.
 * @property nextLabel the spoken label of the button that steps to the next version.
 * @property position the position that is shown for the number of the version, counted from one, and the number of
 * versions.
 * @property spoken what a screen reader says about the shown version, also when the buttons change it.
 * @since 1.0.0
 */
@Immutable
public class MessageBranchStyle(
    public val button: ButtonStyle,
    public val previousIcon: IconGraphic,
    public val nextIcon: IconGraphic,
    public val gap: Dp,
    public val contentGap: Dp,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val previousLabel: String,
    public val nextLabel: String,
    public val position: (current: Int, total: Int) -> String,
    public val spoken: (current: Int, total: Int) -> String,
) {
    /**
     * Returns a copy of this [MessageBranchStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        button: ButtonStyle = this.button,
        previousIcon: IconGraphic = this.previousIcon,
        nextIcon: IconGraphic = this.nextIcon,
        gap: Dp = this.gap,
        contentGap: Dp = this.contentGap,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        previousLabel: String = this.previousLabel,
        nextLabel: String = this.nextLabel,
        position: (current: Int, total: Int) -> String = this.position,
        spoken: (current: Int, total: Int) -> String = this.spoken,
    ): MessageBranchStyle = MessageBranchStyle(
        button = button,
        previousIcon = previousIcon,
        nextIcon = nextIcon,
        gap = gap,
        contentGap = contentGap,
        textStyle = textStyle,
        textColor = textColor,
        previousLabel = previousLabel,
        nextLabel = nextLabel,
        position = position,
        spoken = spoken,
    )

    override fun equals(other: Any?): Boolean = other is MessageBranchStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MessageBranchStyle(" +
        "button=$button, " +
        "previousIcon=$previousIcon, " +
        "nextIcon=$nextIcon, " +
        "gap=$gap, " +
        "contentGap=$contentGap, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "previousLabel=$previousLabel, " +
        "nextLabel=$nextLabel, " +
        "position=$position, " +
        "spoken=$spoken)"

    private fun values(): List<Any?> = listOf(
        button,
        previousIcon,
        nextIcon,
        gap,
        contentGap,
        textStyle,
        textColor,
        previousLabel,
        nextLabel,
        position,
        spoken,
    )
}
