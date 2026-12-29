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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.util.lerp
import com.davils.kiro.ui.motion.art.ArtFrame
import com.davils.kiro.ui.motion.color.ColorGradient
import com.davils.kiro.ui.motion.color.colorsOr
import com.davils.kiro.ui.motion.noise.unitOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private const val GRADIENT_STEPS: Int = 32
private const val HALF: Float = 0.5f
private const val STRAIGHT: Float = PI.toFloat()
private const val MAX_STAGGER: Float = 0.9f
private const val SALT_DELAY: Int = 1
private const val SALT_HEADING: Int = 2
private const val SALT_REACH: Int = 3

internal class SwarmMover(private val style: SwarmArtStyle) {
    private val gradient = ColorGradient()
    private val stagger = style.stagger.coerceIn(minimumValue = 0f, maximumValue = MAX_STAGGER)
    private var shape = SwarmShape(capacity = 0)

    fun move(flight: SwarmFlight, frame: ArtFrame): SwarmShape {
        val start = flight.start
        val goal = flight.figure.yaw + degreesOf(time = frame.time, period = flight.figure.spin)
        if (start == null || flight.isArrived) {
            settle(figure = flight.figure, frame = frame, yaw = goal)
            return shape
        }
        val departure = flight.departure ?: departureOf(flight = flight, start = start, frame = frame, goal = goal)
        flight.departure = departure
        travel(flight = flight, start = start, departure = departure, frame = frame, goal = goal)
        return shape
    }

    private fun departureOf(flight: SwarmFlight, start: SwarmShape, frame: ArtFrame, goal: Float): SwarmDeparture {
        val turn = shortestTurn(from = start.yaw, to = goal).takeIf { flight.isTurn } ?: 0f
        settle(figure = flight.figure, frame = frame, yaw = goal - turn)
        val offsets = SwarmShape(capacity = start.count)
        for (index in 0 until minOf(a = start.count, b = shape.count)) {
            offsets.move(
                index = index,
                x = start.x[index] - shape.x[index],
                y = start.y[index] - shape.y[index],
                z = start.z[index] - shape.z[index],
            )
        }
        return SwarmDeparture(offsets = offsets, turn = turn)
    }

    private fun settle(figure: SwarmFigure, frame: ArtFrame, yaw: Float, capacity: Int = figure.points.size) {
        if (shape.capacity < capacity) shape = SwarmShape(capacity)
        val colors = gradient.of(
            colors = frame.palette.colorsOr(figure.colors ?: style.colors),
            steps = GRADIENT_STEPS,
        )
        val posture = SwarmPosture(
            yaw = yaw + style.sway * waveOf(time = frame.time, period = style.swayPeriod),
            pitch = figure.pitch,
            roll = degreesOf(time = frame.time, period = figure.roll),
            lift = figure.flutter * waveOf(time = frame.time, period = style.flutterPeriod),
        )
        figure.points.forEachIndexed { index, point ->
            posture.place(point = point, index = index, shape = shape)
            val tone = point.tone.coerceIn(minimumValue = 0f, maximumValue = 1f)
            shape.paint(index = index, color = colors[(tone * (GRADIENT_STEPS - 1)).roundToInt()])
            shape.alpha[index] = 1f
            shape.arrival[index] = 1f
        }
        shape.count = figure.points.size
        shape.center = figure.center
        shape.size = figure.size
        shape.scale = figure.scale
        shape.yaw = yaw
        shape.glow = colors[GRADIENT_STEPS / 2]
        shape.symbols = figure.symbols
    }

    private fun travel(
        flight: SwarmFlight,
        start: SwarmShape,
        departure: SwarmDeparture,
        frame: ArtFrame,
        goal: Float,
    ) {
        val figure = flight.figure
        val progress = flight.progress.value
        val share = style.easing.transform(progress)
        val count = max(a = figure.points.size, b = start.count)
        settle(figure = figure, frame = frame, yaw = goal - departure.turn * (1f - share), capacity = count)
        shape.count = count
        shape.center = lerp(start = start.center, stop = figure.center, fraction = share)
        shape.size = lerp(start = start.size, stop = figure.size, fraction = share)
        shape.scale = lerp(start = start.scale, stop = figure.scale, fraction = share)
        shape.glow = lerp(start = start.glow, stop = shape.glow, fraction = progress)
        for (index in 0 until count) {
            val arrival = arrivalOf(index = index, progress = progress, seed = frame.seed.value)
            shape.arrival[index] = arrival
            lead(index = index, arrival = arrival, start = start, departure = departure, goals = figure.points.size)
            if (!flight.isTurn) stray(index = index, arrival = arrival, seed = frame.seed.value)
        }
    }

    private fun arrivalOf(index: Int, progress: Float, seed: Int): Float {
        val delay = unitOf(x = index, y = SALT_DELAY, seed = seed) * stagger
        val local = (progress - delay) / (1f - stagger)
        return style.easing.transform(local.coerceIn(minimumValue = 0f, maximumValue = 1f))
    }

    private fun lead(index: Int, arrival: Float, start: SwarmShape, departure: SwarmDeparture, goals: Int) {
        if (index >= start.count) {
            shape.alpha[index] = arrival
            return
        }
        val color = start.colorAt(index)
        if (index >= goals) {
            shape.move(index = index, x = start.x[index], y = start.y[index], z = start.z[index])
            shape.paint(index = index, color = color)
            shape.alpha[index] = start.alpha[index] * (1f - arrival)
            return
        }
        val left = 1f - arrival
        val offsets = departure.offsets
        shape.move(
            index = index,
            x = shape.x[index] + offsets.x[index] * left,
            y = shape.y[index] + offsets.y[index] * left,
            z = shape.z[index] + offsets.z[index] * left,
        )
        shape.paint(index = index, color = blendOf(start = color, stop = shape.colorAt(index), fraction = arrival))
        shape.alpha[index] = lerp(start = start.alpha[index], stop = 1f, fraction = arrival)
    }

    private fun stray(index: Int, arrival: Float, seed: Int) {
        val bell = sin(arrival * STRAIGHT)
        if (bell <= 0f) return
        val heading = unitOf(x = index, y = SALT_HEADING, seed = seed) * TAU
        val reach = unitOf(x = index, y = SALT_REACH, seed = seed)
        val angle = style.swirl * TAU * bell * (HALF + reach)
        val x = shape.x[index]
        val y = shape.y[index]
        val away = style.scatter * bell * reach
        shape.move(
            index = index,
            x = x * cos(angle) - y * sin(angle) + cos(heading) * away,
            y = x * sin(angle) + y * cos(angle) + sin(heading) * away,
            z = shape.z[index],
        )
    }
}

private fun blendOf(start: Color, stop: Color, fraction: Float): Color {
    if (start == stop || fraction >= 1f) return stop
    return lerp(start = start, stop = stop, fraction = fraction)
}
