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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.effects.EffectClock
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback

private const val TRAVEL_DURATIONS: Int = 4
private const val DWELL_DURATIONS: Int = 3
private const val CLICK_DURATIONS: Int = 2
private const val LABEL_PADDING_STEPS: Float = 2f
private const val LABEL_PADDING_VERTICAL_STEPS: Float = 0.5f

/**
 * A drawn cursor that travels through scripted stops, clicks and shows a label, for a tour of a product inside an
 * area, such as the screenshot of a feature.
 *
 * Place it over the area, with a modifier that fills it; the stops are fractions of its width and height. The cursor
 * rests at a stop, clicks if the stop says so, travels on to the next and starts over after the last. It stands at the
 * first stop while it is outside the window and while the theme asks for reduced motion, and [playback] stops it for
 * good. It takes no pointer input, and it is a picture only, hidden from a screen reader: say in the content what the
 * tour shows.
 *
 * @param stops the stops of the script, in order.
 * @param modifier the modifier of the area the cursor travels in.
 * @param playback whether the cursor travels, to stop it from a button of the application.
 * @param style the look and the motion of the cursor.
 * @param pointer the pointer, whose top left corner is the tip that touches a stop; by default a drawn arrow.
 * @since 1.0.0
 */
@Composable
public fun AnimatedCursor(
    stops: List<CursorStop>,
    modifier: Modifier = Modifier,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: AnimatedCursorStyle = animatedCursorStyle(),
    pointer: @Composable () -> Unit = {
        CursorArrow(
            size = style.pointerSize,
            color = style.pointerColor,
            outline = style.outlineColor,
            outlineWidth = style.outlineWidth,
        )
    },
) {
    val activity = rememberEffectActivity()
    val isRunning = activity.isRunning(playback = playback, isRestedWhenEngaged = false)
    val clock = rememberEffectClock(isRunning = isRunning)
    val route = stops.toList()
    val script = remember(route, style) {
        CursorScript(
            stops = route,
            travel = style.travel.inWholeNanoseconds,
            dwell = style.dwell.inWholeNanoseconds,
            click = style.click.inWholeNanoseconds,
            easing = style.easing,
        )
    }
    DisposableEffect(route) {
        clock.restart()
        onDispose {}
    }
    val index by remember(script) { derivedStateOf { script.indexAt(clock.nanos) } }
    val label = route.getOrNull(index)?.label
    Layout(
        content = { CursorFigure(label = label, script = script, clock = clock, style = style, pointer = pointer) },
        modifier = modifier.effectActivity(activity = activity, isWatchingPointer = false).clearAndSetSemantics {},
        measurePolicy = remember(script, clock) { cursorPolicy(script = script, clock = clock) },
    )
}

@Composable
private fun CursorFigure(
    label: String?,
    script: CursorScript,
    clock: EffectClock,
    style: AnimatedCursorStyle,
    pointer: @Composable () -> Unit,
) {
    val ring = Modifier.drawWithCache {
        val stroke = Stroke(width = style.clickWidth.toPx())
        val radius = style.clickRadius.toPx()
        onDrawBehind {
            script.update(clock.nanos)
            val grown = radius * script.ring
            if (grown > 0f) drawCircle(color = style.clickColor, radius = grown, center = Offset.Zero, style = stroke)
        }
    }
    Box(modifier = ring, contentAlignment = AbsoluteAlignment.TopLeft) {
        pointer()
        if (label != null) CursorLabel(label = label, style = style)
    }
}

@Composable
private fun CursorLabel(label: String, style: AnimatedCursorStyle) {
    val pill = Modifier
        .absolutePadding(left = style.pointerSize, top = style.pointerSize)
        .surface(shape = style.labelShape, color = style.labelColor)
        .padding(style.labelPadding)
    Box(modifier = pill) { Text(text = label, style = style.labelTextStyle, color = style.labelContentColor) }
}

private fun cursorPolicy(script: CursorScript, clock: EffectClock): MeasurePolicy =
    MeasurePolicy { measurables, constraints ->
        val loose = Constraints()
        val figure = measurables.map { measurable -> measurable.measure(loose) }
        val width = constraints.maxWidth.takeIf { constraints.hasBoundedWidth } ?: constraints.minWidth
        val height = constraints.maxHeight.takeIf { constraints.hasBoundedHeight } ?: constraints.minHeight
        layout(width = width, height = height) {
            figure.forEach { placeable ->
                placeable.placeWithLayer(x = 0, y = 0) {
                    script.update(clock.nanos)
                    translationX = script.x * width
                    translationY = script.y * height
                }
            }
        }
    }

internal fun defaultAnimatedCursorStyle(theme: Theme): AnimatedCursorStyle {
    val motion = theme.motion
    val speed = motion.ambient.speed.toDouble()
    val colors = theme.colors
    return AnimatedCursorStyle(
        pointerSize = theme.sizes.md.icon,
        pointerColor = colors.accent.solid,
        outlineColor = colors.surface.raised,
        outlineWidth = theme.borders.thin,
        labelColor = colors.accent.solid,
        labelContentColor = colors.accent.onSolid,
        labelTextStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        labelPadding = PaddingValues(
            horizontal = theme.spacing(steps = LABEL_PADDING_STEPS),
            vertical = theme.spacing(steps = LABEL_PADDING_VERTICAL_STEPS),
        ),
        labelShape = theme.radii.shape(theme.radii.xl4),
        clickColor = colors.accent.solid,
        clickWidth = theme.borders.thick,
        clickRadius = theme.sizes.md.icon,
        travel = motion.durations.long * TRAVEL_DURATIONS / speed,
        dwell = motion.durations.long * DWELL_DURATIONS / speed,
        click = motion.durations.long * CLICK_DURATIONS / speed,
        easing = motion.easings.standard,
    )
}
