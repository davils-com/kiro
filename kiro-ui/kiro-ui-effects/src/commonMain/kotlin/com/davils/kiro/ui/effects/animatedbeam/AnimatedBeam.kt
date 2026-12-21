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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.EffectClock
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback
import kotlin.time.Duration

private const val PERIOD_DURATIONS: Int = 10
private const val LENGTH: Float = 0.2f
private const val CURVATURE: Float = 0.15f

/**
 * A short beam of flat color that travels along a track between the centers of two elements, such as the steps of a
 * data flow or the services an application talks to.
 *
 * Place the beam first in the box that holds both anchors, with a modifier that fills the box, so that it is drawn
 * behind them; mark the two elements with [beamAnchor]. The track is drawn at once; the beam rests while the beam is
 * outside the window and while the theme asks for reduced motion, and [playback] stops it for good. The beam is a
 * picture only and hidden from a screen reader.
 *
 * @param from the anchor the beam starts at.
 * @param to the anchor the beam travels to.
 * @param modifier the modifier of the beam, usually one that fills the box of the anchors.
 * @param isReversed whether the beam travels from [to] to [from] instead.
 * @param playback whether the beam travels, to stop it from a button of the application.
 * @param style the look and the motion of the beam.
 * @since 1.0.0
 */
@Composable
public fun AnimatedBeam(
    from: BeamAnchor,
    to: BeamAnchor,
    modifier: Modifier = Modifier,
    isReversed: Boolean = false,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: AnimatedBeamStyle = animatedBeamStyle(),
) {
    val activity = rememberEffectActivity()
    val isRunning = activity.isRunning(playback = playback, isRestedWhenEngaged = false)
    val clock = rememberEffectClock(isRunning = isRunning)
    var own by remember { mutableStateOf<LayoutCoordinates?>(value = null, policy = neverEqualPolicy()) }
    val beam = Modifier
        .clearAndSetSemantics {}
        .onGloballyPositioned { coordinates -> own = coordinates }
        .drawWithCache {
            val track = BeamTrack(start = centerOf(own, from.coordinates), end = centerOf(own, to.coordinates))
            drawBeam(track = track, clock = clock, isReversed = isReversed, style = style)
        }
    Spacer(modifier = modifier.effectActivity(activity = activity, isWatchingPointer = false).then(beam))
}

private fun centerOf(own: LayoutCoordinates?, anchor: LayoutCoordinates?): Offset? {
    val source = anchor?.takeIf(LayoutCoordinates::isAttached)
    val target = own?.takeIf(LayoutCoordinates::isAttached)
    if (source == null || target == null) return null
    return target.localPositionOf(sourceCoordinates = source, relativeToSource = source.size.toSize().center)
}

private fun CacheDrawScope.drawBeam(
    track: BeamTrack,
    clock: EffectClock,
    isReversed: Boolean,
    style: AnimatedBeamStyle,
): DrawResult {
    val start = track.start
    val end = track.end
    if (start == null || end == null) return onDrawBehind {}
    val path = Path()
    path.traceBeam(start = start, end = end, curvature = style.curvature)
    val measure = PathMeasure()
    measure.setPath(path = path, forceClosed = false)
    val segment = Path()
    val travel = BeamTravel()
    val line = Stroke(width = style.trackWidth.toPx(), cap = StrokeCap.Round)
    val light = Stroke(width = style.beamWidth.toPx(), cap = StrokeCap.Round)
    val period = style.period.inWholeNanoseconds
    val delay = style.delay.inWholeNanoseconds
    return onDrawBehind {
        drawPath(path = path, color = style.trackColor, style = line)
        val nanos = clock.nanos
        travel.update(nanos = nanos, period = period, delay = delay, length = style.length, isReversed = isReversed)
        if (travel.isShown) {
            segment.reset()
            measure.getSegment(
                startDistance = travel.tail * measure.length,
                stopDistance = travel.head * measure.length,
                destination = segment,
                startWithMoveTo = true,
            )
            drawPath(path = segment, color = style.beamColor, style = light)
        }
    }
}

internal fun defaultAnimatedBeamStyle(theme: Theme): AnimatedBeamStyle {
    val motion = theme.motion
    return AnimatedBeamStyle(
        trackColor = theme.colors.stroke.default,
        trackWidth = theme.borders.thick,
        beamColor = theme.colors.accent.solid,
        beamWidth = theme.borders.thick,
        length = LENGTH,
        curvature = CURVATURE,
        period = motion.durations.long * PERIOD_DURATIONS / motion.ambient.speed.toDouble(),
        delay = Duration.ZERO,
    )
}
