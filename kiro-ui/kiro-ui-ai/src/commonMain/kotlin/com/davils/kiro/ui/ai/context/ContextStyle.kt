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

package com.davils.kiro.ui.ai.context

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.progress.ProgressStyle
import com.davils.kiro.ui.components.tooltip.TooltipStyle
import com.davils.kiro.ui.core.state.StateValue

/**
 * The look and the texts of a [Context] meter and of its card.
 *
 * @property triggerHeight the least height of the trigger, which grows with the text.
 * @property triggerPadding the space at the start and the end of the trigger.
 * @property triggerGap the space between the ring and the percentage of the trigger.
 * @property triggerShape the shape of the trigger and of its focus outline.
 * @property triggerContainer the color behind the trigger in each state.
 * @property colorAnimation how the color behind the trigger changes.
 * @property ringSize the size of the ring, which grows with the text.
 * @property ringThickness the thickness of the ring.
 * @property trackColor the color of the unused part of the ring and of the bar in the card.
 * @property normalColor the color of the used part while the use is below [warningAt].
 * @property warningColor the color of the used part from [warningAt] on.
 * @property criticalColor the color of the used part from [criticalAt] on.
 * @property warningAt the share of the context window from which the use is shown as a warning.
 * @property criticalAt the share of the context window from which the use is shown as critical.
 * @property ringAnimation how the ring follows a changed use.
 * @property percentStyle the text style of the percentage of the trigger.
 * @property percentColor the color of the percentage of the trigger.
 * @property card how the card opens and closes beside the trigger; its container stays empty, since [panel] draws the
 * card.
 * @property cardPlacement where the card opens beside the trigger.
 * @property panel the surface of the card.
 * @property cardWidth the width of the card, which grows with the text.
 * @property cardGap the space between the parts of the card.
 * @property titleStyle the text style of the title of the card and of its percentage.
 * @property titleColor the color of the title of the card and of its percentage.
 * @property labelStyle the text style of the names of the parts.
 * @property labelColor the color of the names of the parts and of the line below the bar.
 * @property valueStyle the text style of the numbers of the parts.
 * @property valueColor the color of the numbers of the parts.
 * @property meter the look of the bar in the card; its indicator takes the color of the use.
 * @property dividerColor the color of the lines between the parts of the card.
 * @property dividerWidth the width of the lines between the parts of the card.
 * @property title the title of the card and the name of the meter.
 * @property inputLabel the name of the tokens of the input.
 * @property outputLabel the name of the tokens of the output.
 * @property reasoningLabel the name of the tokens spent on reasoning.
 * @property cacheLabel the name of the tokens read from a cache.
 * @property costLabel the name of the cost.
 * @property percent writes a share of the context window as a percentage.
 * @property tokens writes a number of tokens.
 * @property usage the line below the bar, with the tokens in use and the most.
 * @property cost writes the cost.
 * @property summary what a screen reader says about the use.
 * @since 1.0.0
 */
@Immutable
public class ContextStyle(
    public val triggerHeight: Dp,
    public val triggerPadding: Dp,
    public val triggerGap: Dp,
    public val triggerShape: Shape,
    public val triggerContainer: StateValue<Color>,
    public val colorAnimation: AnimationSpec<Color>,
    public val ringSize: Dp,
    public val ringThickness: Dp,
    public val trackColor: Color,
    public val normalColor: Color,
    public val warningColor: Color,
    public val criticalColor: Color,
    public val warningAt: Float,
    public val criticalAt: Float,
    public val ringAnimation: AnimationSpec<Float>,
    public val percentStyle: TextStyle,
    public val percentColor: Color,
    public val card: TooltipStyle,
    public val cardPlacement: Placement,
    public val panel: PanelStyle,
    public val cardWidth: Dp,
    public val cardGap: Dp,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val valueStyle: TextStyle,
    public val valueColor: Color,
    public val meter: ProgressStyle,
    public val dividerColor: Color,
    public val dividerWidth: Dp,
    public val title: String,
    public val inputLabel: String,
    public val outputLabel: String,
    public val reasoningLabel: String,
    public val cacheLabel: String,
    public val costLabel: String,
    public val percent: (fraction: Float) -> String,
    public val tokens: (count: Long) -> String,
    public val usage: (used: Long, max: Long) -> String,
    public val cost: (money: Money) -> String,
    public val summary: (fraction: Float, used: Long, max: Long) -> String,
) {
    /**
     * Returns a copy of this [ContextStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        triggerHeight: Dp = this.triggerHeight,
        triggerPadding: Dp = this.triggerPadding,
        triggerGap: Dp = this.triggerGap,
        triggerShape: Shape = this.triggerShape,
        triggerContainer: StateValue<Color> = this.triggerContainer,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        ringSize: Dp = this.ringSize,
        ringThickness: Dp = this.ringThickness,
        trackColor: Color = this.trackColor,
        normalColor: Color = this.normalColor,
        warningColor: Color = this.warningColor,
        criticalColor: Color = this.criticalColor,
        warningAt: Float = this.warningAt,
        criticalAt: Float = this.criticalAt,
        ringAnimation: AnimationSpec<Float> = this.ringAnimation,
        percentStyle: TextStyle = this.percentStyle,
        percentColor: Color = this.percentColor,
        card: TooltipStyle = this.card,
        cardPlacement: Placement = this.cardPlacement,
        panel: PanelStyle = this.panel,
        cardWidth: Dp = this.cardWidth,
        cardGap: Dp = this.cardGap,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        valueStyle: TextStyle = this.valueStyle,
        valueColor: Color = this.valueColor,
        meter: ProgressStyle = this.meter,
        dividerColor: Color = this.dividerColor,
        dividerWidth: Dp = this.dividerWidth,
        title: String = this.title,
        inputLabel: String = this.inputLabel,
        outputLabel: String = this.outputLabel,
        reasoningLabel: String = this.reasoningLabel,
        cacheLabel: String = this.cacheLabel,
        costLabel: String = this.costLabel,
        percent: (fraction: Float) -> String = this.percent,
        tokens: (count: Long) -> String = this.tokens,
        usage: (used: Long, max: Long) -> String = this.usage,
        cost: (money: Money) -> String = this.cost,
        summary: (fraction: Float, used: Long, max: Long) -> String = this.summary,
    ): ContextStyle = ContextStyle(
        triggerHeight = triggerHeight,
        triggerPadding = triggerPadding,
        triggerGap = triggerGap,
        triggerShape = triggerShape,
        triggerContainer = triggerContainer,
        colorAnimation = colorAnimation,
        ringSize = ringSize,
        ringThickness = ringThickness,
        trackColor = trackColor,
        normalColor = normalColor,
        warningColor = warningColor,
        criticalColor = criticalColor,
        warningAt = warningAt,
        criticalAt = criticalAt,
        ringAnimation = ringAnimation,
        percentStyle = percentStyle,
        percentColor = percentColor,
        card = card,
        cardPlacement = cardPlacement,
        panel = panel,
        cardWidth = cardWidth,
        cardGap = cardGap,
        titleStyle = titleStyle,
        titleColor = titleColor,
        labelStyle = labelStyle,
        labelColor = labelColor,
        valueStyle = valueStyle,
        valueColor = valueColor,
        meter = meter,
        dividerColor = dividerColor,
        dividerWidth = dividerWidth,
        title = title,
        inputLabel = inputLabel,
        outputLabel = outputLabel,
        reasoningLabel = reasoningLabel,
        cacheLabel = cacheLabel,
        costLabel = costLabel,
        percent = percent,
        tokens = tokens,
        usage = usage,
        cost = cost,
        summary = summary,
    )

    override fun equals(other: Any?): Boolean = other is ContextStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ContextStyle(" +
        "triggerHeight=$triggerHeight, " +
        "triggerPadding=$triggerPadding, " +
        "triggerGap=$triggerGap, " +
        "triggerShape=$triggerShape, " +
        "triggerContainer=$triggerContainer, " +
        "colorAnimation=$colorAnimation, " +
        "ringSize=$ringSize, " +
        "ringThickness=$ringThickness, " +
        "trackColor=$trackColor, " +
        "normalColor=$normalColor, " +
        "warningColor=$warningColor, " +
        "criticalColor=$criticalColor, " +
        "warningAt=$warningAt, " +
        "criticalAt=$criticalAt, " +
        "ringAnimation=$ringAnimation, " +
        "percentStyle=$percentStyle, " +
        "percentColor=$percentColor, " +
        "card=$card, " +
        "cardPlacement=$cardPlacement, " +
        "panel=$panel, " +
        "cardWidth=$cardWidth, " +
        "cardGap=$cardGap, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "valueStyle=$valueStyle, " +
        "valueColor=$valueColor, " +
        "meter=$meter, " +
        "dividerColor=$dividerColor, " +
        "dividerWidth=$dividerWidth, " +
        "title=$title, " +
        "inputLabel=$inputLabel, " +
        "outputLabel=$outputLabel, " +
        "reasoningLabel=$reasoningLabel, " +
        "cacheLabel=$cacheLabel, " +
        "costLabel=$costLabel, " +
        "percent=$percent, " +
        "tokens=$tokens, " +
        "usage=$usage, " +
        "cost=$cost, " +
        "summary=$summary)"

    private fun values(): List<Any?> = listOf(
        triggerHeight,
        triggerPadding,
        triggerGap,
        triggerShape,
        triggerContainer,
        colorAnimation,
        ringSize,
        ringThickness,
        trackColor,
        normalColor,
        warningColor,
        criticalColor,
        warningAt,
        criticalAt,
        ringAnimation,
        percentStyle,
        percentColor,
        card,
        cardPlacement,
        panel,
        cardWidth,
        cardGap,
        titleStyle,
        titleColor,
        labelStyle,
        labelColor,
        valueStyle,
        valueColor,
        meter,
        dividerColor,
        dividerWidth,
        title,
        inputLabel,
        outputLabel,
        reasoningLabel,
        cacheLabel,
        costLabel,
        percent,
        tokens,
        usage,
        cost,
        summary,
    )
}
