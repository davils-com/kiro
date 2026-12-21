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

package com.davils.kiro.ui.effects.tiltmarquee

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectClock
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.marquee.MarqueeDirection
import com.davils.kiro.ui.effects.marquee.MarqueeStyleKey
import com.davils.kiro.ui.effects.marquee.MarqueeTrack
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback

private const val COLUMNS: Int = 4
private const val GAP_STEPS: Float = 4f
private const val PITCH: Float = 40f
private const val TURN: Float = -20f
private const val SCALE: Float = 1.5f
private const val PERSPECTIVE: Float = 12f

/**
 * Tiles in a tilted plane whose columns scroll endlessly, one up and the next down, such as the screens of a product
 * behind a headline.
 *
 * The tiles are given out to the columns in turn. The columns rest while the pointer is over the plane or the focus is
 * inside it, while it is outside the window and while the theme asks for reduced motion; [playback] stops them for
 * good. A screen reader finds each tile once, where it was composed.
 *
 * @param count the number of tiles.
 * @param modifier the modifier of the plane, which fills the size it is given.
 * @param playback whether the columns move, to stop them from a button of the application.
 * @param style the plane, the columns and the motion.
 * @param tile a tile by its index, as wide as its column.
 * @since 1.0.0
 */
@Composable
public fun TiltMarquee(
    count: Int,
    modifier: Modifier = Modifier,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: TiltMarqueeStyle = tiltMarqueeStyle(),
    tile: @Composable (index: Int) -> Unit,
) {
    val activity = rememberEffectActivity()
    val isRunning = activity.isRunning(playback = playback, isRestedWhenEngaged = style.track.isRestedWhenEngaged)
    val clock = rememberEffectClock(isRunning = isRunning)
    val plane = Modifier.fillMaxSize().graphicsLayer {
        cameraDistance = style.perspective * density
        rotationX = style.pitch
        rotationZ = style.turn
        scaleX = style.scale
        scaleY = style.scale
    }
    Box(modifier = modifier.clipToBounds().effectActivity(activity)) {
        Row(modifier = plane, horizontalArrangement = Arrangement.spacedBy(style.gap)) {
            repeat(style.columns) { column ->
                val tiles = tilesOf(column = column, columns = style.columns, count = count)
                val track = Modifier.weight(1f).fillMaxHeight()
                MarqueeColumn(column = column, clock = clock, style = style, modifier = track) {
                    tiles.forEach { index -> tile(index) }
                }
            }
        }
    }
}

@Composable
private fun MarqueeColumn(
    column: Int,
    clock: EffectClock,
    style: TiltMarqueeStyle,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val direction = remember(column) {
        MarqueeDirection(orientation = Orientation.Vertical, isReversed = column % 2 == 1)
    }
    MarqueeTrack(clock = clock, direction = direction, style = style.track, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(style.track.gap)) { content() }
    }
}

internal fun defaultTiltMarqueeStyle(theme: Theme): TiltMarqueeStyle = TiltMarqueeStyle(
    track = theme.components.resolve(MarqueeStyleKey, theme).resolve(theme),
    columns = COLUMNS,
    gap = theme.spacing(steps = GAP_STEPS),
    pitch = PITCH,
    turn = TURN,
    scale = SCALE,
    perspective = PERSPECTIVE,
)
