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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback

private const val GAP_STEPS: Float = 8f
private const val SPEED_STEPS: Float = 10f

/**
 * Content that scrolls endlessly along a row or a column, such as the logos of customers or the headlines of a day.
 *
 * The content is composed once and repeated as often as the marquee is long, behind edges that cut it hard. It moves
 * towards the start of a row and the top of a column. The marquee rests while the pointer is over it or the focus is
 * inside it, while it is outside the window and while the theme asks for reduced motion; [playback] stops it for good.
 * A screen reader finds the content once, where it was composed.
 *
 * @param modifier the modifier of the marquee, which fills the width of a row and the height of a column it is given.
 * @param orientation whether the content scrolls along a row or a column.
 * @param isReversed whether the content moves towards the end of the row or the bottom of the column instead.
 * @param playback whether the marquee plays, to stop it from a button of the application.
 * @param style the look and the speed of the marquee.
 * @param content the content that scrolls, laid out as long as it wants along the marquee.
 * @since 1.0.0
 */
@Composable
public fun Marquee(
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    isReversed: Boolean = false,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: MarqueeStyle = marqueeStyle(),
    content: @Composable () -> Unit,
) {
    val activity = rememberEffectActivity()
    val isRunning = activity.isRunning(playback = playback, isRestedWhenEngaged = style.isRestedWhenEngaged)
    val clock = rememberEffectClock(isRunning = isRunning)
    val direction = remember(orientation, isReversed) {
        MarqueeDirection(orientation = orientation, isReversed = isReversed)
    }
    MarqueeTrack(
        clock = clock,
        direction = direction,
        style = style,
        modifier = modifier.effectActivity(activity),
        content = content,
    )
}

internal fun defaultMarqueeStyle(theme: Theme): MarqueeStyle = MarqueeStyle(
    gap = theme.spacing(steps = GAP_STEPS),
    speed = theme.spacing(steps = SPEED_STEPS) * theme.motion.ambient.speed,
    isRestedWhenEngaged = true,
)
