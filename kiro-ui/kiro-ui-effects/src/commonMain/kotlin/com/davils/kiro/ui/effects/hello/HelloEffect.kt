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

package com.davils.kiro.ui.effects.hello

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectClock
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback
import com.davils.kiro.ui.effects.texts.EffectsTexts
import com.davils.kiro.ui.effects.theme
import kotlinx.coroutines.flow.first

private const val HEIGHT_STEPS: Float = 20f
private const val STROKE_STEPS: Float = 1f
private const val DURATIONS: Int = 8

/**
 * A drawing that is written stroke by stroke, as by a pen, such as a greeting on a page of welcome; by default a
 * handwritten "hello".
 *
 * The drawing keeps its proportions in the height of the style. The pen rests while the drawing is outside the window,
 * and [playback] stops it; once the drawing is complete, [onFinish] is called. While the theme asks for reduced motion
 * the drawing is complete at once. A screen reader hears [contentDescription] as the text of a picture.
 *
 * @param modifier the modifier of the drawing.
 * @param drawing what is drawn.
 * @param playback whether the pen moves, to stop it from a button of the application.
 * @param style the look, the motion and the text of the drawing.
 * @param contentDescription what the drawing says, for a screen reader; by default the greeting of the style.
 * @param onFinish called once the drawing is complete.
 * @since 1.0.0
 */
@Composable
public fun HelloEffect(
    modifier: Modifier = Modifier,
    drawing: HelloDrawing = HelloDrawing.Greeting,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: HelloEffectStyle = helloEffectStyle(),
    contentDescription: String = style.label,
    onFinish: () -> Unit = {},
) {
    val paths = remember(drawing) { HelloPaths(drawing) }
    var isFinished by remember(drawing) { mutableStateOf(false) }
    val isReduced = theme.motion.isReduced
    val activity = rememberEffectActivity()
    val isAwake = activity.isRunning(playback = playback, isRestedWhenEngaged = false)
    val clock = rememberEffectClock(isRunning = isAwake && !isFinished)
    val finish by rememberUpdatedState(onFinish)
    val duration = style.duration.inWholeNanoseconds
    DisposableEffect(paths) {
        clock.restart()
        onDispose {}
    }
    LaunchedEffect(paths, isReduced, duration) {
        if (!isReduced && !isFinished) snapshotFlow { clock.nanos >= duration }.first { isDone -> isDone }
        if (!isFinished) finish()
        isFinished = true
    }
    val ratio = drawing.width / drawing.height
    val described = Modifier.clearAndSetSemantics {
        this.contentDescription = contentDescription
        role = Role.Image
    }
    val pen = Modifier.drawWithCache {
        drawPen(paths = paths, drawing = drawing, clock = clock, style = style, isDone = isReduced || isFinished)
    }
    val sized = Modifier
        .height(style.height.scaledWithText())
        .aspectRatio(ratio = ratio, matchHeightConstraintsFirst = true)
    val drawn = sized.then(described).then(pen)
    Spacer(modifier = modifier.effectActivity(activity = activity, isWatchingPointer = false).then(drawn))
}

private fun CacheDrawScope.drawPen(
    paths: HelloPaths,
    drawing: HelloDrawing,
    clock: EffectClock,
    style: HelloEffectStyle,
    isDone: Boolean,
): DrawResult {
    val factor = minOf(a = size.width / drawing.width, b = size.height / drawing.height)
    val left = (size.width - drawing.width * factor) / 2f
    val top = (size.height - drawing.height * factor) / 2f
    val pen = Stroke(width = style.strokeWidth.toPx() / factor, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val segment = Path()
    val schedule = paths.schedule
    val duration = style.duration.inWholeNanoseconds.coerceAtLeast(minimumValue = 1L)
    return onDrawBehind {
        val time = (clock.nanos.toFloat() / duration).coerceAtMost(maximumValue = 1f)
        schedule.update(fraction = 1f.takeIf { isDone } ?: style.easing.transform(time))
        translate(left = left, top = top) {
            scale(scale = factor, pivot = Offset.Zero) {
                drawStrokes(paths = paths, segment = segment, color = style.color, pen = pen)
            }
        }
    }
}

private fun DrawScope.drawStrokes(paths: HelloPaths, segment: Path, color: Color, pen: Stroke) {
    val schedule = paths.schedule
    for (index in 0 until schedule.complete) drawPath(path = paths.strokes[index], color = color, style = pen)
    val measure = paths.measures.getOrNull(schedule.complete)
    if (measure == null || schedule.partial <= 0f) return
    segment.reset()
    measure.getSegment(startDistance = 0f, stopDistance = schedule.partial, destination = segment)
    drawPath(path = segment, color = color, style = pen)
}

internal fun defaultHelloEffectStyle(theme: Theme): HelloEffectStyle {
    val motion = theme.motion
    return HelloEffectStyle(
        height = theme.spacing(steps = HEIGHT_STEPS),
        color = theme.colors.content.strong,
        strokeWidth = theme.spacing(steps = STROKE_STEPS),
        duration = motion.durations.long * DURATIONS / motion.ambient.speed.toDouble(),
        easing = motion.easings.ease,
        label = EffectsTexts.hello.label.text(theme.formats),
    )
}
