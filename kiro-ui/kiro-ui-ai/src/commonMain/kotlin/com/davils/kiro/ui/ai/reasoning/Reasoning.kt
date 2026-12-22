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

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.Shimmer
import com.davils.kiro.ui.ai.disclosure.ShimmerText
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Brain
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlin.time.Duration

private const val SHIMMER_PERIODS: Int = 3

/**
 * Shows the reasoning of an assistant in a block that folds: its header says that the assistant thinks and, once it is
 * done, how long it thought.
 *
 * The block opens by itself when [isStreaming] turns `true` and closes when it turns `false` again, both through
 * [onExpandedChange], so that a person sees the reasoning while it arrives. While the assistant thinks, the text of
 * the header turns between two colors, and it stays still when the motion is reduced. The text of the header is said
 * to a screen reader when it changes.
 *
 * @param text the reasoning, which may grow while it streams.
 * @param isStreaming whether the assistant still thinks.
 * @param expanded whether the reasoning is shown.
 * @param onExpandedChange called with the new value when the header or the start and end of the stream ask to show or
 * hide the reasoning.
 * @param modifier the modifier of the reasoning, which fills the width of its parent.
 * @param duration how long the assistant thought, or `null` when it is unknown.
 * @param style the look and the texts of the reasoning.
 * @since 1.0.0
 */
@Composable
public fun Reasoning(
    text: String,
    isStreaming: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    duration: Duration? = null,
    style: ReasoningStyle = reasoningStyle(),
) {
    val change by rememberUpdatedState(onExpandedChange)
    var isLastStreaming by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isStreaming) {
        if (isStreaming != isLastStreaming) change(isStreaming)
        isLastStreaming = isStreaming
    }
    val label = labelOf(isStreaming = isStreaming, duration = duration, style = style)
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
            ShimmerText(
                text = label,
                style = style.labelStyle,
                color = LocalContentColor.current,
                shimmer = Shimmer(
                    color = style.shimmerColor,
                    period = style.shimmerPeriod,
                    easing = style.shimmerEasing,
                ).takeIf { isStreaming && style.isShimmering },
                modifier = Modifier.weight(1f).announcedOnChange(label),
            )
        },
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(start = style.indent),
            style = style.textStyle,
            color = style.textColor,
        )
    }
}

private fun labelOf(isStreaming: Boolean, duration: Duration?, style: ReasoningStyle): String {
    if (isStreaming) return style.thinking
    return duration?.let { time -> style.thoughtFor(ReasoningText.secondsOf(time)) } ?: style.thoughtBriefly
}

internal fun defaultReasoningStyle(theme: Theme): ReasoningStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val body = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    return ReasoningStyle(
        disclosure = defaultDisclosureStyle(theme),
        icon = Lucide.Brain,
        iconSize = size.icon,
        labelStyle = body,
        thinking = AiTexts.reasoning.thinking.text(theme.formats),
        thoughtFor = ReasoningText(theme.formats)::thoughtFor,
        thoughtBriefly = AiTexts.reasoning.thoughtBriefly.text(theme.formats),
        shimmerColor = theme.colors.content.strong,
        shimmerPeriod = theme.motion.durations.long * SHIMMER_PERIODS,
        shimmerEasing = theme.motion.easings.standard,
        isShimmering = !theme.motion.isReduced,
        textStyle = body,
        textColor = theme.colors.content.subtle,
        indent = size.icon + size.gap,
    )
}
