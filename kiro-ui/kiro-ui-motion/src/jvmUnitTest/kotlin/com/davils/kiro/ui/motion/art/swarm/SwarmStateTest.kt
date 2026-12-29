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

import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.art.ArtRenderer
import com.davils.kiro.ui.motion.fixture.Render
import com.davils.kiro.ui.motion.fixture.drawInto
import com.davils.kiro.ui.motion.fixture.rendererOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.time.Duration.Companion.seconds

private const val TINY: Float = 0.001f
private const val FAR: Float = 0.2f
private const val FEW: Int = 60
private const val GLOBE_YAW: Float = 170f
private const val BACK: Float = 180f
private const val NEARLY: Float = 10f

private val style: SwarmArtStyle = defaultSwarmArtStyle(Theme.light()).copy(sway = 0f)

private fun SwarmState.renderer(): ArtRenderer = SwarmArt(state = this, style = style).rendererOf()

private fun SwarmState.drawnBy(renderer: ArtRenderer, render: Render = Render()): SwarmShape {
    renderer.drawInto(render)
    return drawn.shouldNotBeNull().copy()
}

private fun SwarmShape.distanceTo(other: SwarmShape): Float {
    val indices = 0 until minOf(a = count, b = other.count)
    return indices.maxOf { index ->
        maxOf(
            a = abs(x[index] - other.x[index]),
            b = abs(y[index] - other.y[index]),
            c = abs(z[index] - other.z[index]),
        )
    }
}

private fun SwarmShape.radii(): List<Float> = (0 until count).map { index -> hypot(x = x[index], y = z[index]) }

class SwarmStateTest : FunSpec({
    test("starts a flight where the particles are and ends it on the points of the figure") {
        val state = SwarmState(ring())
        val renderer = state.renderer()
        val before = state.drawnBy(renderer)

        state.flyFor(figure = square(), millis = 0)
        state.isFlying shouldBe true
        state.drawnBy(renderer).distanceTo(before) shouldBeLessThan TINY

        state.flyFor(figure = square(), millis = FLIGHT_MILLIS)
        state.isFlying shouldBe false
        state.drawnBy(renderer).distanceTo(SwarmState(square()).run { drawnBy(renderer()) }) shouldBeLessThan TINY
    }

    test("does not jump when another figure is asked for in the middle of a flight") {
        val state = SwarmState(ring())
        val renderer = state.renderer()
        val rest = state.drawnBy(renderer)
        state.flyHalfway(to = square())
        val halfway = state.drawnBy(renderer)

        halfway.distanceTo(rest) shouldBeGreaterThan FAR
        state.flyFor(figure = ring(), millis = 0)
        state.drawnBy(renderer).distanceTo(halfway) shouldBeLessThan TINY
    }

    test("turns a figure rigidly on the shortest way when only its direction changes") {
        val state = SwarmState(ring().copy(yaw = -GLOBE_YAW))
        val renderer = state.renderer()
        val before = state.drawnBy(renderer)

        state.flyHalfway(to = ring().copy(yaw = GLOBE_YAW))
        val halfway = state.drawnBy(renderer)

        val radii = halfway.radii().zip(before.radii())
        radii.maxOf { [now, then] -> abs(now - then) } shouldBeLessThan TINY
        abs(shortestTurn(from = halfway.yaw, to = BACK)) shouldBeLessThan NEARLY
    }

    test("keeps turning a figure that spins while it flies elsewhere, without a jump") {
        val state = SwarmState(ring().copy(spin = 10.seconds))
        val renderer = state.renderer()
        val at = Render(time = 4.seconds)
        val before = state.drawnBy(renderer = renderer, render = at)

        state.flyFor(figure = ring().copy(yaw = 90f), millis = 0)
        state.drawnBy(renderer = renderer, render = at).distanceTo(before) shouldBeLessThan TINY
    }

    test("lets particles appear and vanish when a figure has more or fewer points") {
        val state = SwarmState(ring(count = FEW))
        val renderer = state.renderer()
        state.drawnBy(renderer).count shouldBe FEW

        state.flyHalfway(to = ring())
        state.drawnBy(renderer).alpha.last() shouldBeLessThan 1f
        state.flyFor(figure = ring(), millis = FLIGHT_MILLIS)
        state.drawnBy(renderer).count shouldBe POINTS
        state.flyHalfway(to = ring(count = FEW))
        state.drawnBy(renderer).count shouldBe POINTS
    }

    test("shows a figure at once and leaves the one it shows alone") {
        val state = SwarmState(ring())
        state.show(square())
        state.figure shouldBe square()
        state.isFlying shouldBe false

        state.show(square())
        state.flyFor(figure = ring(), millis = FLIGHT_MILLIS)
        state.isFlying shouldBe false
    }
})
