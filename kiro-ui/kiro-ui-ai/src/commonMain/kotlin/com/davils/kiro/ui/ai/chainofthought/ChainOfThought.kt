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

package com.davils.kiro.ui.ai.chainofthought

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.StateMark
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleDashed
import com.davils.kiro.ui.icons.lucide.CircleDot
import com.davils.kiro.ui.icons.lucide.Lightbulb
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows the steps an assistant went through in a block that folds, each with an icon, a label, a description, the
 * badges of its results and room for a picture, and the icons joined by a line.
 *
 * Each step tells a screen reader its state, and the label of the step that goes on is said when it changes.
 *
 * @param steps the steps, in their order.
 * @param expanded whether the steps are shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the steps.
 * @param modifier the modifier of the chain of thought, which fills the width of its parent.
 * @param style the look and the texts of the chain of thought.
 * @param picture the content below the texts of the step at the given index, such as a picture it found; nothing by
 * default.
 * @since 1.0.0
 */
@Composable
public fun ChainOfThought(
    steps: List<ThoughtStep>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: ChainOfThoughtStyle = chainOfThoughtStyle(),
    picture: @Composable ColumnScope.(index: Int) -> Unit = {},
) {
    val active = steps.firstOrNull { step -> step.state == StepState.Active }?.label.orEmpty()
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier,
        header = {
            Icon(
                icon = style.icon,
                contentDescription = null,
                style = IconStyle(size = style.iconSize.scaledWithText()),
            )
            Text(
                text = style.title,
                modifier = Modifier.weight(1f).announcedOnChange(active),
                style = style.titleStyle,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(style.stepGap)) {
            steps.forEachIndexed { index, step ->
                Step(step = step, isLast = index == steps.lastIndex, style = style) { picture(index) }
            }
        }
    }
}

@Composable
private fun Step(
    step: ThoughtStep,
    isLast: Boolean,
    style: ChainOfThoughtStyle,
    picture: @Composable ColumnScope.() -> Unit,
) {
    val color = colorOf(state = step.state, style = style)
    val spoken = spokenOf(state = step.state, style = style)
    val icon = style.iconSize.scaledWithText()
    val line = Modifier.joined(isShown = !isLast, icon = icon, style = style)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(line)
            .semantics(mergeDescendants = true) { stateDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(style.textGap),
    ) {
        val mark = step.icon ?: iconOf(state = step.state, style = style)
        StateMark(icon = mark, color = color, size = style.iconSize, spin = null)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(style.textGap)) {
            Text(text = step.label, style = style.labelStyle, color = color)
            if (step.description.isNotEmpty()) {
                Text(text = step.description, style = style.descriptionStyle, color = style.descriptionColor)
            }
            if (step.results.isNotEmpty()) Results(results = step.results, style = style)
            picture()
        }
    }
}

@Composable
private fun Results(results: List<String>, style: ChainOfThoughtStyle) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(style.resultGap),
        verticalArrangement = Arrangement.spacedBy(style.resultGap),
    ) {
        results.forEach { result -> Badge(style = style.resultBadge) { Text(text = result) } }
    }
}

private fun Modifier.joined(isShown: Boolean, icon: Dp, style: ChainOfThoughtStyle): Modifier {
    if (!isShown) return this
    return drawBehind {
        val center = icon.toPx() / 2
        val x = center.takeIf { layoutDirection == LayoutDirection.Ltr } ?: size.width - center
        val gap = style.connectorGap.toPx()
        drawLine(
            color = style.connector.color,
            start = Offset(x = x, y = icon.toPx() + gap),
            end = Offset(x = x, y = size.height + style.stepGap.toPx() - gap),
            strokeWidth = style.connector.width.toPx(),
        )
    }
}

private fun iconOf(state: StepState, style: ChainOfThoughtStyle): IconGraphic = when (state) {
    StepState.Done -> style.doneIcon
    StepState.Active -> style.activeIcon
    StepState.Pending -> style.pendingIcon
}

private fun colorOf(state: StepState, style: ChainOfThoughtStyle): Color = when (state) {
    StepState.Done -> style.doneColor
    StepState.Active -> style.activeColor
    StepState.Pending -> style.pendingColor
}

private fun spokenOf(state: StepState, style: ChainOfThoughtStyle): String = when (state) {
    StepState.Done -> style.doneText
    StepState.Active -> style.activeText
    StepState.Pending -> style.pendingText
}

internal fun defaultChainOfThoughtStyle(theme: Theme): ChainOfThoughtStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val body = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    val texts = AiTexts.chainOfThought
    return ChainOfThoughtStyle(
        disclosure = defaultDisclosureStyle(theme),
        icon = Lucide.Lightbulb,
        iconSize = size.icon,
        titleStyle = body,
        title = texts.title.text(theme.formats),
        doneIcon = Lucide.CircleCheck,
        activeIcon = Lucide.CircleDot,
        pendingIcon = Lucide.CircleDashed,
        doneColor = theme.colors.content.default,
        activeColor = theme.colors.content.strong,
        pendingColor = theme.colors.content.subtle,
        labelStyle = body.copy(fontWeight = FontWeight.Medium),
        descriptionStyle = TextStyle(fontFamily = sans, fontSize = scale.xs.fontSize, lineHeight = scale.xs.lineHeight),
        descriptionColor = theme.colors.content.subtle,
        doneText = texts.done.text(theme.formats),
        activeText = texts.active.text(theme.formats),
        pendingText = texts.pending.text(theme.formats),
        resultBadge = BadgeStyles.Default.resolve(theme, BadgeVariant.Secondary),
        resultGap = theme.spacing(steps = 1.5f),
        stepGap = theme.spacing(steps = 3f),
        textGap = size.gap,
        connector = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
        connectorGap = theme.spacing(steps = 1f),
    )
}
