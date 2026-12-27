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

package com.davils.kiro.ui.components.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

private const val SEPARATOR: String = ", "

/**
 * A row or a column of numbered steps that shows how far a task of several parts has come.
 *
 * Every step before [current] is done, the step at [current] is the one being worked on and the steps after it are
 * still to come; a [current] of the number of steps marks all of them as done. A screen reader hears the place and the
 * state of every step. With [onCurrentChange] a step is a control that can be chosen, with the pointer or with Space
 * or Enter, and [isLinear] then keeps the steps beyond the next one closed. The content of the current step is shown
 * below the row, and in a column below its title. The steps hold no state: to go on or back, change [current] from
 * buttons of your own, such as `Button(onClick = { step += 1 }, enabled = step < 3) { Text("Next") }`.
 *
 * @param current the place of the current step, counted from zero.
 * @param modifier the modifier of the steps.
 * @param onCurrentChange called with the place of a step when it is chosen, or `null` for steps that only show.
 * @param orientation whether the steps lie in a row or in a column.
 * @param isLinear whether only the steps up to the one after the current step can be chosen.
 * @param style the look and the texts of the steps; `stepsStyle(StepsSize.Sm)` gives another size.
 * @param indicator the content of the indicator of a step, by default [StepsIndicator]; it gets the place of the step,
 * counted from zero, and its status.
 * @param content the steps, declared in the scope with [StepsScope.step].
 * @since 1.0.0
 */
@Composable
public fun Steps(
    current: Int,
    modifier: Modifier = Modifier,
    onCurrentChange: ((Int) -> Unit)? = null,
    orientation: Orientation = Orientation.Horizontal,
    isLinear: Boolean = false,
    style: StepsStyle = stepsStyle(),
    indicator: @Composable (index: Int, status: StepStatus) -> Unit = { index, status ->
        StepsIndicator(index = index, status = status, style = style)
    },
    content: StepsScope.() -> Unit,
) {
    val entries = StepsScopeImpl().apply(content).entries
    val progress = StepsProgress(current = current, isLinear = isLinear)
    val step: @Composable (Int) -> Unit = { index ->
        val entry = entries[index]
        val status = progress.statusOf(index)
        val state = StepState(
            status = status,
            isEnabled = entry.isEnabled && progress.isReachable(index),
            isStacked = orientation == Orientation.Vertical,
            spoken = style.positionLabel(index + 1, entries.size) + SEPARATOR + labelOf(status = status, style = style),
        )
        val choose = onCurrentChange?.let { change -> { change(index) } }
        Step(entry = entry, state = state, style = style, onClick = choose) { indicator(index, status) }
    }
    val lines = entries.indices.map { index ->
        style.completedSeparatorColor.takeIf { progress.isDone(index) } ?: style.separatorColor
    }
    when (orientation) {
        Orientation.Horizontal -> {
            StepsRow(lines = lines, style = style, modifier = modifier, step = step) {
                key(current) { entries.getOrNull(current)?.content?.invoke() }
            }
        }

        Orientation.Vertical -> {
            StepsColumn(lines = lines, style = style, modifier = modifier, step = step) { index ->
                entries[index].content?.takeIf { index == current }
            }
        }
    }
}

/**
 * The default content of the indicator of a step: a check once the step is done, otherwise its number.
 *
 * @param index the place of the step, counted from zero.
 * @param status where the step stands in the progress.
 * @param style the style that gives the icon and writes the number.
 * @since 1.0.0
 */
@Composable
public fun StepsIndicator(index: Int, status: StepStatus, style: StepsStyle = stepsStyle()) {
    if (status == StepStatus.Completed) Icon(icon = style.completedIcon, contentDescription = null)
    if (status != StepStatus.Completed) Text(text = style.number(index + 1))
}

@Composable
private fun StepsRow(
    lines: List<Color>,
    style: StepsStyle,
    modifier: Modifier,
    step: @Composable (Int) -> Unit,
    shown: @Composable () -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.contentGap)) {
        Row(modifier = Modifier.selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
            lines.forEachIndexed { index, color ->
                step(index)
                if (index < lines.lastIndex) {
                    val line = Modifier
                        .weight(1f)
                        .padding(horizontal = style.separatorGap)
                        .widthIn(min = style.separatorLength)
                        .height(style.separatorThickness)
                        .background(color)
                    Box(modifier = line)
                }
            }
        }
        shown()
    }
}

@Composable
private fun StepsColumn(
    lines: List<Color>,
    style: StepsStyle,
    modifier: Modifier,
    step: @Composable (Int) -> Unit,
    shown: (Int) -> (@Composable () -> Unit)?,
) {
    val indicator = style.indicatorSize.scaledWithText()
    Column(modifier = modifier.selectableGroup()) {
        lines.forEachIndexed { index, color ->
            val isLast = index == lines.lastIndex
            val rail = Modifier.drawBehind {
                val x = (style.triggerPadding + indicator / 2).toPx()
                val top = (style.triggerPadding + indicator + style.separatorGap).toPx()
                val bottom = size.height + (style.triggerPadding - style.separatorGap).toPx()
                val mirrored = (size.width - x).takeIf { layoutDirection == LayoutDirection.Rtl } ?: x
                drawLine(
                    color = color,
                    start = Offset(x = mirrored, y = top),
                    end = Offset(x = mirrored, y = bottom),
                    strokeWidth = style.separatorThickness.toPx(),
                )
            }
            Column(modifier = rail.takeUnless { isLast } ?: Modifier) {
                step(index)
                val below = Modifier
                    .padding(start = style.triggerPadding + indicator + style.gap, bottom = style.contentGap)
                    .heightIn(min = style.separatorLength.takeUnless { isLast } ?: Dp.Hairline)
                Box(modifier = below) { shown(index)?.invoke() }
            }
        }
    }
}

@Composable
private fun Step(
    entry: StepEntry,
    state: StepState,
    style: StepsStyle,
    onClick: (() -> Unit)?,
    indicator: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val interaction = source.collectInteractionState(isDisabled = !state.isEnabled)
    val isLit = interaction.isHovered && state.isEnabled && onClick != null
    val hover by animateColor(
        targetValue = style.hoverColor.takeIf { isLit } ?: Color.Transparent,
        animationSpec = style.colorAnimation,
    )
    val spoken = Modifier.semantics(mergeDescendants = true) { stateDescription = state.spoken }
    val outline = Modifier.focusOutline(
        source = source,
        shape = style.triggerShape,
        color = style.outline.color,
        width = style.outline.width,
    )
    val trigger = onClick?.let { click ->
        val choosing = Modifier.selectable(
            selected = state.status == StepStatus.Current,
            interactionSource = source,
            indication = null,
            enabled = state.isEnabled,
            role = Role.Tab,
            onClick = click,
        )
        Modifier
            .hoverable(interactionSource = source, enabled = state.isEnabled)
            .pressableCursor(enabled = state.isEnabled)
            .focusAnchor()
            .then(choosing)
    }
    val isFaded = onClick != null && !entry.isEnabled
    val look = Modifier
        .alpha(disabledAlphaOf(isDisabled = isFaded, alpha = style.disabledAlpha))
        .surface(shape = style.triggerShape, color = hover)
        .then(outline)
        .then(spoken)
        .then(trigger ?: Modifier)
        .padding(style.triggerPadding)
    Row(
        modifier = look,
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.Top.takeIf { state.isStacked } ?: Alignment.CenterVertically,
    ) {
        IndicatorBox(status = state.status, interaction = interaction, style = style, content = indicator)
        Column(
            modifier = Modifier.heightIn(min = style.indicatorSize.scaledWithText()),
            verticalArrangement = Arrangement.Center,
        ) {
            val color = style.upcomingTitleColor.takeIf { state.status == StepStatus.Upcoming } ?: style.titleColor
            Text(text = entry.title, style = style.titleStyle, color = color)
            entry.description?.let { description ->
                Text(text = description, style = style.descriptionStyle, color = style.descriptionColor)
            }
        }
    }
}

@Composable
private fun IndicatorBox(
    status: StepStatus,
    interaction: InteractionState,
    style: StepsStyle,
    content: @Composable () -> Unit,
) {
    val palette = colorsOf(status = status, style = style)
    val colors = palette.animate(state = interaction, animation = style.colorAnimation)
    val border = Border(width = style.indicatorBorder, color = colors.border)
    val face = Modifier
        .size(style.indicatorSize.scaledWithText())
        .surface(shape = style.indicatorShape, color = colors.container, border = border)
    Box(modifier = face, contentAlignment = Alignment.Center) {
        CompositionLocalProvider(
            LocalContentColor provides colors.content,
            LocalTextStyle provides style.indicatorTextStyle,
            LocalIconStyle provides IconStyle(size = style.iconSize),
            content = content,
        )
    }
}

private fun colorsOf(status: StepStatus, style: StepsStyle): StateColors = when (status) {
    StepStatus.Completed -> style.completed
    StepStatus.Current -> style.current
    StepStatus.Upcoming -> style.upcoming
}

private fun labelOf(status: StepStatus, style: StepsStyle): String = when (status) {
    StepStatus.Completed -> style.completedLabel
    StepStatus.Current -> style.currentLabel
    StepStatus.Upcoming -> style.upcomingLabel
}
