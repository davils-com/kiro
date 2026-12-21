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

package com.davils.kiro.ui.ai.disclosure

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import com.davils.kiro.ui.components.collapsible.CollapsibleStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlin.time.Duration

private const val HALF_TURN: Float = 180f

internal fun defaultDisclosureStyle(theme: Theme): DisclosureStyle = DisclosureStyle(
    chevron = Lucide.ChevronDown,
    chevronSize = theme.sizes.sm.icon,
    chevronTurn = HALF_TURN,
    headerColor = theme.colors.content.subtle,
    headerHoverColor = theme.colors.content.strong,
    headerGap = theme.sizes.sm.gap,
    headerVerticalPadding = theme.spacing(steps = 1f),
    contentGap = theme.spacing(steps = 2f),
    focusShape = theme.radii.shape(theme.radii.sm),
    colorAnimation = theme.motionOf(theme.motion.durations.short),
    turnAnimation = theme.motionOf(theme.motion.durations.medium),
    motion = CollapsibleStyles.Default.resolve(theme),
)

internal fun <T> Theme.motionOf(duration: Duration): AnimationSpec<T> {
    if (motion.isReduced) return snap()
    return tween(durationMillis = duration.inWholeMilliseconds.toInt(), easing = motion.easings.standard)
}
