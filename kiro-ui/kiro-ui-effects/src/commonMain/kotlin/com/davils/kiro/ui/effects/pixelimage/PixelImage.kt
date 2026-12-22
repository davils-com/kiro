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

package com.davils.kiro.ui.effects.pixelimage

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback
import com.davils.kiro.ui.effects.theme
import kotlinx.coroutines.flow.first

private const val COLUMNS: Int = 12
private const val ROWS: Int = 8
private const val SEED: Int = 7
private const val DURATIONS: Int = 4

/**
 * A picture that appears block by block in a grid, at random or row by row or column by column, such as a portrait
 * on a page of a team. A block that has not appeared yet is covered in a flat color.
 *
 * The picture appears once, while it is inside the window; [playback] holds it. While the theme asks for reduced motion
 * the picture is whole at once. A screen reader hears [contentDescription] as the text of a picture, from the start.
 *
 * @param painter the picture.
 * @param contentDescription what the picture shows, for a screen reader, or `null` for a picture that only decorates.
 * @param modifier the modifier of the picture.
 * @param contentScale how the picture fills its bounds.
 * @param playback whether the blocks appear, to hold them from a button of the application.
 * @param style the grid, the order and the motion of the picture.
 * @since 1.0.0
 */
@Composable
public fun PixelImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: PixelImageStyle = pixelImageStyle(),
) {
    val sequence = remember(style.columns, style.rows, style.order, style.seed) {
        PixelSequence(columns = style.columns, rows = style.rows, order = style.order, seed = style.seed)
    }
    var isWhole by remember(painter) { mutableStateOf(false) }
    val isReduced = theme.motion.isReduced
    val activity = rememberEffectActivity()
    val isAwake = activity.isRunning(playback = playback, isRestedWhenEngaged = false)
    val clock = rememberEffectClock(isRunning = isAwake && !isWhole)
    val duration = style.duration.inWholeNanoseconds.coerceAtLeast(minimumValue = 1L)
    DisposableEffect(painter) {
        clock.restart()
        onDispose {}
    }
    LaunchedEffect(painter, isReduced, duration) {
        if (!isReduced) snapshotFlow { clock.nanos >= duration }.first { isDone -> isDone }
        isWhole = true
    }
    val described = Modifier.semantics {
        if (contentDescription != null) {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    }
    val covered = Modifier.drawWithContent {
        drawContent()
        val time = (clock.nanos.toFloat() / duration).coerceAtMost(maximumValue = 1f)
        val shown = sequence.size.takeIf { isWhole || isReduced } ?: sequence.countAt(style.easing.transform(time))
        drawCover(sequence = sequence, shown = shown, color = style.coverColor)
    }
    val painted = Modifier.clipToBounds().paint(painter = painter, contentScale = contentScale)
    val watched = modifier.effectActivity(activity = activity, isWatchingPointer = false)
    val picture = painted.then(covered)
    Box(modifier = watched.then(described).then(picture))
}

internal fun defaultPixelImageStyle(theme: Theme): PixelImageStyle = PixelImageStyle(
    columns = COLUMNS,
    rows = ROWS,
    order = PixelOrder.Random,
    seed = SEED,
    coverColor = theme.colors.fill.soft,
    duration = theme.motion.durations.long * DURATIONS,
    easing = theme.motion.easings.standard,
)
