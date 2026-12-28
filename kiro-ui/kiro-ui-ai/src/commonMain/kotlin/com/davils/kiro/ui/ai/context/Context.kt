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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.kit.TABULAR
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.hovercard.HoverCardStyle
import com.davils.kiro.ui.components.hovercard.HoverCardStyles
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.components.progress.ProgressStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.components.tooltip.TooltipStyle
import com.davils.kiro.ui.components.tooltip.TooltipStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.elevation.BoxShadow
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf

private const val FULL_TURN: Float = 360f
private const val TOP: Float = -90f
private const val WARNING_AT: Float = 0.75f
private const val CRITICAL_AT: Float = 0.9f

/**
 * Shows how much of its context window an assistant used: a quiet trigger with a ring and a percentage, and, while the
 * pointer is over it or the keyboard is on it, a card with the tokens in use and the most, the parts they come from and
 * what they cost.
 *
 * The ring and the bar of the card take the warning and then the critical color as the window fills. Numbers and the
 * cost are written in the language of the theme. A screen reader says the use when the keyboard reaches the trigger.
 *
 * @param usage the use of the context window, as the caller counted it.
 * @param modifier the modifier of the trigger.
 * @param style the look and the texts of the meter.
 * @since 1.0.0
 */
@Composable
public fun Context(usage: ContextUsage, modifier: Modifier = Modifier, style: ContextStyle = contextStyle()) {
    val shares = remember(key1 = usage, key2 = style.warningAt, key3 = style.criticalAt) {
        ContextShares(usage = usage, warningAt = style.warningAt, criticalAt = style.criticalAt)
    }
    val color = colorOf(tone = shares.tone, style = style)
    Tooltip(
        tooltip = { ContextCard(usage = usage, shares = shares, color = color, style = style) },
        modifier = modifier,
        placement = style.cardPlacement,
        style = style.card,
    ) {
        ContextTrigger(usage = usage, shares = shares, color = color, style = style)
    }
}

@Composable
private fun ContextTrigger(usage: ContextUsage, shares: ContextShares, color: Color, style: ContextStyle) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState()
    val target = style.triggerContainer.resolve(state)
    val container = animateColor(targetValue = target, animationSpec = style.colorAnimation)
    val swept = animateFloatAsState(targetValue = shares.fraction, animationSpec = style.ringAnimation)
    val summary = style.summary(shares.fraction, usage.usedTokens, usage.maxTokens)
    Row(
        modifier = Modifier
            .heightIn(min = style.triggerHeight.scaledWithText())
            .focusOutline(source = source, shape = style.triggerShape)
            .background(color = container.value, shape = style.triggerShape)
            .hoverable(interactionSource = source)
            .focusAnchor()
            .focusable(interactionSource = source)
            .padding(horizontal = style.triggerPadding)
            .clearAndSetSemantics {
                contentDescription = style.title
                stateDescription = summary
                progressBarRangeInfo = ProgressBarRangeInfo(current = shares.fraction, range = 0f..1f)
            },
        horizontalArrangement = Arrangement.spacedBy(style.triggerGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(style.ringSize.scaledWithText())
                .drawBehind { drawRing(sweep = swept.value, color = color, style = style) },
        )
        Text(text = style.percent(shares.fraction), style = style.percentStyle, color = style.percentColor)
    }
}

@Composable
private fun ContextCard(usage: ContextUsage, shares: ContextShares, color: Color, style: ContextStyle) {
    Column(
        modifier = Modifier.width(style.cardWidth.scaledWithText()).panel(style.panel),
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = style.title, modifier = Modifier.weight(1f), style = style.titleStyle, color = style.titleColor)
            Text(text = style.percent(shares.fraction), style = style.titleStyle, color = style.titleColor)
        }
        Progress(value = shares.fraction, style = style.meter.copy(indicatorColor = color))
        Text(
            text = style.usage(usage.usedTokens, usage.maxTokens),
            style = style.labelStyle,
            color = style.labelColor,
        )
        if (shares.parts.isNotEmpty()) Divider(style = style)
        shares.parts.forEach { (part, count) ->
            Line(label = labelOf(part = part, style = style), value = style.tokens(count), style = style)
        }
        usage.cost?.let { money ->
            Divider(style = style)
            Line(label = style.costLabel, value = style.cost(money), style = style)
        }
    }
}

@Composable
private fun Line(label: String, value: String, style: ContextStyle) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, modifier = Modifier.weight(1f), style = style.labelStyle, color = style.labelColor)
        Text(text = value, style = style.valueStyle, color = style.valueColor)
    }
}

@Composable
private fun Divider(style: ContextStyle) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.dividerWidth)
            .background(style.dividerColor),
    )
}

private fun labelOf(part: ContextPart, style: ContextStyle): String = when (part) {
    ContextPart.Input -> style.inputLabel
    ContextPart.Output -> style.outputLabel
    ContextPart.Reasoning -> style.reasoningLabel
    ContextPart.Cache -> style.cacheLabel
}

private fun colorOf(tone: ContextTone, style: ContextStyle): Color = when (tone) {
    ContextTone.Normal -> style.normalColor
    ContextTone.Warning -> style.warningColor
    ContextTone.Critical -> style.criticalColor
}

private fun DrawScope.drawRing(sweep: Float, color: Color, style: ContextStyle) {
    val width = style.ringThickness.toPx()
    val extent = size.minDimension - width
    val origin = Offset(x = (size.width - extent) / 2f, y = (size.height - extent) / 2f)
    val box = Size(width = extent, height = extent)
    val stroke = Stroke(width = width, cap = StrokeCap.Butt)
    drawArc(
        color = style.trackColor,
        startAngle = 0f,
        sweepAngle = FULL_TURN,
        useCenter = false,
        topLeft = origin,
        size = box,
        style = stroke,
    )
    if (sweep <= 0f) return
    drawArc(
        color = color,
        startAngle = TOP,
        sweepAngle = sweep * FULL_TURN,
        useCenter = false,
        topLeft = origin,
        size = box,
        style = stroke,
    )
}

internal fun defaultContextStyle(theme: Theme): ContextStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val size = theme.sizes.sm
    val text = ContextText(theme.formats)
    val hover = HoverCardStyles.Default.resolve(theme)
    val tabular = theme.textStyleOf(size = scale.xs).copy(fontFeatureSettings = TABULAR)
    val figures = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium)
    return ContextStyle(
        triggerHeight = size.height,
        triggerPadding = size.padding,
        triggerGap = size.gap,
        triggerShape = theme.radii.shape(theme.radii.md),
        triggerContainer = theme.triggerContainer(),
        colorAnimation = theme.tweenOf(duration = theme.motion.durations.short),
        ringSize = size.icon,
        ringThickness = theme.borders.thick,
        trackColor = colors.fill.hover,
        normalColor = colors.accent.solid,
        warningColor = colors.status.warning.solid,
        criticalColor = colors.status.critical.solid,
        warningAt = WARNING_AT,
        criticalAt = CRITICAL_AT,
        ringAnimation = theme.sizeTransition(),
        percentStyle = figures.copy(fontFeatureSettings = TABULAR),
        percentColor = colors.content.strong,
        card = theme.card(hover),
        cardPlacement = Placement(side = Side.Top, sideOffset = theme.spacing(steps = 1.5f)),
        panel = hover.panel.copy(padding = theme.sizes.md.padding),
        cardWidth = theme.spacing(steps = 64f),
        cardGap = theme.spacing(steps = 2f),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        labelStyle = theme.textStyleOf(size = scale.xs),
        labelColor = colors.content.subtle,
        valueStyle = tabular,
        valueColor = colors.content.strong,
        meter = ProgressStyles.Default.resolve(theme).copy(trackColor = colors.fill.hover),
        dividerColor = colors.stroke.hairline,
        dividerWidth = theme.borders.thin,
        title = AiTexts.context.title.text(theme.formats),
        inputLabel = AiTexts.context.input.text(theme.formats),
        outputLabel = AiTexts.context.output.text(theme.formats),
        reasoningLabel = AiTexts.context.reasoning.text(theme.formats),
        cacheLabel = AiTexts.context.cache.text(theme.formats),
        costLabel = AiTexts.context.cost.text(theme.formats),
        percent = text::percent,
        tokens = text::tokens,
        usage = text::usage,
        cost = text::cost,
        summary = text::summary,
    )
}

private fun Theme.triggerContainer(): StateValue<Color> = StateValue(
    default = Color.Transparent,
    hovered = colors.fill.soft,
    pressed = colors.fill.hover,
    focusVisible = colors.fill.soft,
)

private fun Theme.card(hover: HoverCardStyle): TooltipStyle {
    val none = spacing(steps = 0f)
    return TooltipStyles.Default.resolve(this).copy(
        container = Color.Transparent,
        border = Border(width = none, color = Color.Transparent),
        shadow = BoxShadow.None,
        horizontalPadding = none,
        verticalPadding = none,
        maxWidth = spacing(steps = 100f),
        arrowSize = none,
        openDelay = hover.openDelay,
        closeDelay = hover.closeDelay,
    )
}
