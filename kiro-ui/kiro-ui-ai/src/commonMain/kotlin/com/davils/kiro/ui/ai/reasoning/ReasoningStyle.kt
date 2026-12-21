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

package com.davils.kiro.ui.ai.reasoning

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of a [Reasoning].
 *
 * @property disclosure the look of the header that shows or hides the reasoning and of the motion of the text.
 * @property icon the icon at the start of the header.
 * @property iconSize the size of the icon, which grows with the text.
 * @property labelStyle the text style of the header.
 * @property thinking the text of the header while the assistant thinks.
 * @property thoughtFor the text of the header once the assistant is done, for the seconds it thought.
 * @property thoughtBriefly the text of the header once the assistant is done, when the time it thought is unknown.
 * @property shimmerColor the color the text of the header turns to and back from while the assistant thinks.
 * @property shimmerPeriod how long the text of the header takes to turn to the shimmer color.
 * @property shimmerEasing the easing of the turn to the shimmer color.
 * @property isShimmering whether the text of the header changes its color while the assistant thinks; `false` keeps it
 * still.
 * @property textStyle the text style of the reasoning.
 * @property textColor the color of the reasoning.
 * @property indent the space in front of the reasoning, which lines it up with the text of the header.
 * @since 1.0.0
 */
@Immutable
public class ReasoningStyle(
    public val disclosure: DisclosureStyle,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val labelStyle: TextStyle,
    public val thinking: String,
    public val thoughtFor: (seconds: Long) -> String,
    public val thoughtBriefly: String,
    public val shimmerColor: Color,
    public val shimmerPeriod: Duration,
    public val shimmerEasing: Easing,
    public val isShimmering: Boolean,
    public val textStyle: TextStyle,
    public val textColor: Color,
    public val indent: Dp,
) {
    /**
     * Returns a copy of this [ReasoningStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        labelStyle: TextStyle = this.labelStyle,
        thinking: String = this.thinking,
        thoughtFor: (seconds: Long) -> String = this.thoughtFor,
        thoughtBriefly: String = this.thoughtBriefly,
        shimmerColor: Color = this.shimmerColor,
        shimmerPeriod: Duration = this.shimmerPeriod,
        shimmerEasing: Easing = this.shimmerEasing,
        isShimmering: Boolean = this.isShimmering,
        textStyle: TextStyle = this.textStyle,
        textColor: Color = this.textColor,
        indent: Dp = this.indent,
    ): ReasoningStyle = ReasoningStyle(
        disclosure = disclosure,
        icon = icon,
        iconSize = iconSize,
        labelStyle = labelStyle,
        thinking = thinking,
        thoughtFor = thoughtFor,
        thoughtBriefly = thoughtBriefly,
        shimmerColor = shimmerColor,
        shimmerPeriod = shimmerPeriod,
        shimmerEasing = shimmerEasing,
        isShimmering = isShimmering,
        textStyle = textStyle,
        textColor = textColor,
        indent = indent,
    )

    override fun equals(other: Any?): Boolean = other is ReasoningStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ReasoningStyle(" +
        "disclosure=$disclosure, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "labelStyle=$labelStyle, " +
        "thinking=$thinking, " +
        "thoughtFor=$thoughtFor, " +
        "thoughtBriefly=$thoughtBriefly, " +
        "shimmerColor=$shimmerColor, " +
        "shimmerPeriod=$shimmerPeriod, " +
        "shimmerEasing=$shimmerEasing, " +
        "isShimmering=$isShimmering, " +
        "textStyle=$textStyle, " +
        "textColor=$textColor, " +
        "indent=$indent)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        icon,
        iconSize,
        labelStyle,
        thinking,
        thoughtFor,
        thoughtBriefly,
        shimmerColor,
        shimmerPeriod,
        shimmerEasing,
        isShimmering,
        textStyle,
        textColor,
        indent,
    )
}
