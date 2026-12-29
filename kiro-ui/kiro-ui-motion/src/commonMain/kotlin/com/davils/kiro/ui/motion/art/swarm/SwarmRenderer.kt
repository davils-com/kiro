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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import com.davils.kiro.ui.motion.art.ArtFrame
import com.davils.kiro.ui.motion.art.ArtRenderer
import com.davils.kiro.ui.motion.noise.pickOf
import com.davils.kiro.ui.motion.noise.unitOf
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.time.Duration

private const val HALF: Float = 0.5f
private const val FINENESS: Float = 16f
private const val CYCLES: Int = 4096
private const val SALT_KEPT: Int = 4
private const val SALT_CHANGE: Int = 5
private const val SALT_SYMBOL: Int = 6
private const val SALT_HOVER: Int = 7

internal class SwarmRenderer(
    private val state: SwarmState,
    private val style: SwarmArtStyle,
    measurer: TextMeasurer?,
) : ArtRenderer {
    private val mover = SwarmMover(style)
    private val pointer = SwarmPointer(style)
    private val ink = Paint()
    private val symbols = SwarmSymbols(measurer = measurer, style = style)

    override fun DrawScope.drawFrame(frame: ArtFrame) {
        val flight = state.flight
        val shape = mover.move(flight = flight, frame = frame)
        state.drawn = shape
        pointer.follow(frame)
        if (size.minDimension <= 0f) return
        val breath = 1f + style.breath * waveOf(time = frame.time, period = style.breathPeriod)
        val look = SwarmLook(
            shape = shape,
            center = Offset(x = shape.center.x * size.width, y = shape.center.y * size.height),
            radius = shape.size * size.minDimension * HALF * breath,
            symbols = symbols.atlasOf(symbols = flight.figure.symbols, density = this),
            formerSymbols = symbols.atlasOf(symbols = flight.start?.symbols, density = this),
            highlight = style.highlight ?: frame.palette.highlight,
            shine = shineAt(frame),
            hover = shareOf(time = frame.time, period = style.hoverPeriod) * TAU,
        )
        glow(look)
        val density = style.density * frame.quality.density
        scale(scale = 1f / FINENESS, pivot = Offset.Zero) {
            for (index in 0 until shape.count) {
                val isKept = unitOf(x = index, y = SALT_KEPT, seed = frame.seed.value) < density
                if (isKept) particle(index = index, look = look, frame = frame)
            }
        }
    }

    private fun DrawScope.glow(look: SwarmLook) {
        val radius = look.radius * 2f * style.glowReach
        if (style.glow <= 0f || radius <= 0f) return
        val colors = listOf(look.shape.glow.copy(alpha = style.glow.coerceAtMost(maximumValue = 1f)), Color.Transparent)
        drawRect(Brush.radialGradient(colors = colors, center = look.center, radius = radius))
    }

    private fun DrawScope.particle(index: Int, look: SwarmLook, frame: ArtFrame) {
        val shape = look.shape
        val depth = shape.z[index]
        val nearness = ((depth + 1f) * HALF).coerceIn(minimumValue = 0f, maximumValue = 1f)
        val opacity = lerp(start = style.farAlpha, stop = style.nearAlpha, fraction = nearness) * shape.alpha[index]
        if (opacity <= 0f) return
        val phase = look.hover + unitOf(x = index, y = SALT_HOVER, seed = frame.seed.value) * TAU
        val place = Offset(
            x = shape.x[index] + cos(phase) * style.hover,
            y = shape.y[index] + sin(phase) * style.hover,
        )
        val home = look.center + place * look.radius
        val shine = shineOf(distance = abs(shape.y[index] - look.shine))
        mark(
            index = index,
            look = look,
            frame = frame,
            position = with(pointer) { pushed(home) } * FINENESS,
            magnification = (shape.scale * (1f + depth * style.depth)).coerceAtLeast(minimumValue = 0f) * FINENESS,
            color = lerp(start = shape.colorAt(index), stop = look.highlight, fraction = shine)
                .copy(alpha = opacity.coerceAtMost(maximumValue = 1f)),
        )
    }

    private fun DrawScope.mark(
        index: Int,
        look: SwarmLook,
        frame: ArtFrame,
        position: Offset,
        magnification: Float,
        color: Color,
    ) {
        val atlas = look.symbolsAt(index)
        if (atlas == null) {
            drawCircle(color = color, radius = style.dotRadius.toPx() * magnification, center = position)
            return
        }
        val tick = tickOf(index = index, arrival = look.shape.arrival[index], frame = frame)
        val symbol = pickOf(size = atlas.size, x = index, y = tick, z = SALT_SYMBOL, seed = frame.seed.value)
        ink.color = color
        atlas.draw(
            canvas = drawContext.canvas,
            index = symbol,
            center = position,
            magnification = magnification,
            paint = ink,
        )
    }

    private fun tickOf(index: Int, arrival: Float, frame: ArtFrame): Int {
        val changes = frame.time.phase(periodOf(arrival) * CYCLES) * CYCLES
        return floor(changes + unitOf(x = index, y = SALT_CHANGE, seed = frame.seed.value)).toInt()
    }

    private fun periodOf(arrival: Float): Duration {
        if (arrival < 1f) return style.flightChangePeriod
        return style.changePeriod
    }

    private fun shineAt(frame: ArtFrame): Float {
        val phase = shareOf(time = frame.time, period = style.shinePeriod)
        val edge = 1f + style.shineWidth
        return lerp(start = edge, stop = -edge, fraction = phase)
    }

    private fun shineOf(distance: Float): Float {
        if (style.shineWidth <= 0f || distance >= style.shineWidth) return 0f
        return (style.shine * (1f - distance / style.shineWidth)).coerceIn(minimumValue = 0f, maximumValue = 1f)
    }
}
