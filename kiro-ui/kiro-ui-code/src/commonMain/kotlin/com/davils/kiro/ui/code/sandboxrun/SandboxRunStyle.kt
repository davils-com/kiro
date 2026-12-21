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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.console.ConsoleStyle
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [SandboxRun].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property action the look of the buttons that start and stop the run.
 * @property runIcon the icon of the button that starts the run.
 * @property runLabel the label of the button that starts the run.
 * @property stopIcon the icon of the button that stops the run.
 * @property stopLabel the label of the button that stops the run.
 * @property badge the look of the badge of the state, which takes its colors from the tone of the state.
 * @property statusTone picks the colors of the badge of a state.
 * @property statusLabel writes the name of a state.
 * @property metaStyle the text style of the duration and the exit code.
 * @property metaColor the color of the duration.
 * @property exitCodeLabel writes the exit code.
 * @property successColor the color of the exit code 0.
 * @property failureColor the color of every other exit code.
 * @property console the look of the output.
 * @since 1.0.0
 */
@Immutable
public class SandboxRunStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val action: ButtonStyle,
    public val runIcon: IconGraphic,
    public val runLabel: String,
    public val stopIcon: IconGraphic,
    public val stopLabel: String,
    public val badge: BadgeStyle,
    public val statusTone: (status: SandboxStatus) -> StatusColor,
    public val statusLabel: (status: SandboxStatus) -> String,
    public val metaStyle: TextStyle,
    public val metaColor: Color,
    public val exitCodeLabel: (code: Int) -> String,
    public val successColor: Color,
    public val failureColor: Color,
    public val console: ConsoleStyle,
) {
    /**
     * Returns a copy of this [SandboxRunStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        action: ButtonStyle = this.action,
        runIcon: IconGraphic = this.runIcon,
        runLabel: String = this.runLabel,
        stopIcon: IconGraphic = this.stopIcon,
        stopLabel: String = this.stopLabel,
        badge: BadgeStyle = this.badge,
        statusTone: (status: SandboxStatus) -> StatusColor = this.statusTone,
        statusLabel: (status: SandboxStatus) -> String = this.statusLabel,
        metaStyle: TextStyle = this.metaStyle,
        metaColor: Color = this.metaColor,
        exitCodeLabel: (code: Int) -> String = this.exitCodeLabel,
        successColor: Color = this.successColor,
        failureColor: Color = this.failureColor,
        console: ConsoleStyle = this.console,
    ): SandboxRunStyle = SandboxRunStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        action = action,
        runIcon = runIcon,
        runLabel = runLabel,
        stopIcon = stopIcon,
        stopLabel = stopLabel,
        badge = badge,
        statusTone = statusTone,
        statusLabel = statusLabel,
        metaStyle = metaStyle,
        metaColor = metaColor,
        exitCodeLabel = exitCodeLabel,
        successColor = successColor,
        failureColor = failureColor,
        console = console,
    )

    override fun equals(other: Any?): Boolean = other is SandboxRunStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SandboxRunStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "action=$action, " +
        "runIcon=$runIcon, " +
        "runLabel=$runLabel, " +
        "stopIcon=$stopIcon, " +
        "stopLabel=$stopLabel, " +
        "badge=$badge, " +
        "statusTone=$statusTone, " +
        "statusLabel=$statusLabel, " +
        "metaStyle=$metaStyle, " +
        "metaColor=$metaColor, " +
        "exitCodeLabel=$exitCodeLabel, " +
        "successColor=$successColor, " +
        "failureColor=$failureColor, " +
        "console=$console)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        action,
        runIcon,
        runLabel,
        stopIcon,
        stopLabel,
        badge,
        statusTone,
        statusLabel,
        metaStyle,
        metaColor,
        exitCodeLabel,
        successColor,
        failureColor,
        console,
    )
}
