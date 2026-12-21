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

package com.davils.kiro.ui.ai.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.Shimmer
import com.davils.kiro.ui.ai.disclosure.ShimmerText
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ListChecks
import com.davils.kiro.ui.icons.lucide.Lucide

private const val SHIMMER_PERIODS: Int = 3

/**
 * Shows a plan of an assistant in a card that folds: a header with its title and description and, while expanded,
 * its numbered steps and a footer for an action, such as a button that carries the plan out.
 *
 * While the plan streams, its title and steps turn between two colors, and they stay still when the motion is reduced.
 *
 * @param plan the title, the description and the steps of the plan.
 * @param expanded whether the steps and the footer are shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the steps.
 * @param modifier the modifier of the card, which fills the width of its parent.
 * @param isStreaming whether the plan still arrives.
 * @param style the look and the texts of the plan.
 * @param footer the actions below the steps, aligned to the end, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun Plan(
    plan: PlanOutline,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isStreaming: Boolean = false,
    style: PlanStyle = planStyle(),
    footer: (@Composable RowScope.() -> Unit)? = null,
) {
    val look = Shimmer(color = style.shimmerColor, period = style.shimmerPeriod, easing = style.shimmerEasing)
    val shimmer = look.takeIf { isStreaming && style.isShimmering }
    val icon = IconStyle(size = style.iconSize.scaledWithText())
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier.then(
            Modifier
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(horizontal = style.padding, vertical = style.padding / 2),
        ),
        header = {
            Icon(icon = style.icon, contentDescription = null, style = icon)
            Column(modifier = Modifier.weight(1f)) {
                val color = LocalContentColor.current
                ShimmerText(text = plan.title, style = style.titleStyle, color = color, shimmer = shimmer)
                if (plan.description.isNotEmpty()) {
                    Text(text = plan.description, style = style.descriptionStyle, color = style.descriptionColor)
                }
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = style.indent, bottom = style.padding / 2),
            verticalArrangement = Arrangement.spacedBy(style.stepGap),
        ) {
            plan.steps.forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(style.numberGap)) {
                    Text(text = style.stepNumber(index + 1), style = style.stepStyle, color = style.numberColor)
                    ShimmerText(text = step, style = style.stepStyle, color = style.stepColor, shimmer = shimmer)
                }
            }
            footer?.let { actions ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = style.footerGap),
                    horizontalArrangement = Arrangement.spacedBy(style.footerGap, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

internal fun defaultPlanStyle(theme: Theme): PlanStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val body = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    val strong = theme.colors.content.strong
    return PlanStyle(
        disclosure = defaultDisclosureStyle(theme).copy(headerColor = strong, headerHoverColor = strong),
        container = theme.colors.surface.raised,
        border = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
        shape = theme.radii.shape(theme.radii.md),
        padding = theme.spacing(steps = 4f),
        icon = Lucide.ListChecks,
        iconSize = size.icon,
        titleStyle = body.copy(fontWeight = FontWeight.SemiBold),
        descriptionStyle = body,
        descriptionColor = theme.colors.content.subtle,
        stepStyle = body,
        stepColor = theme.colors.content.default,
        numberColor = theme.colors.content.subtle,
        stepNumber = PlanText(theme.formats)::stepNumber,
        stepGap = theme.spacing(steps = 2f),
        numberGap = size.gap,
        indent = size.icon + size.gap,
        footerGap = theme.spacing(steps = 2f),
        shimmerColor = theme.colors.content.subtle,
        shimmerPeriod = theme.motion.durations.long * SHIMMER_PERIODS,
        shimmerEasing = theme.motion.easings.standard,
        isShimmering = !theme.motion.isReduced,
    )
}
