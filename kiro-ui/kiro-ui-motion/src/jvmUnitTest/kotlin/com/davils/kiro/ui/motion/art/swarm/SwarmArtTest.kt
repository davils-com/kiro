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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.fixture.ArtCase
import com.davils.kiro.ui.motion.fixture.Render
import com.davils.kiro.ui.motion.fixture.ValueCase
import com.davils.kiro.ui.motion.fixture.artChecks
import com.davils.kiro.ui.motion.fixture.colorCount
import com.davils.kiro.ui.motion.fixture.drawInto
import com.davils.kiro.ui.motion.fixture.extremeChecks
import com.davils.kiro.ui.motion.fixture.fingerprint
import com.davils.kiro.ui.motion.fixture.later
import com.davils.kiro.ui.motion.fixture.print
import com.davils.kiro.ui.motion.fixture.render
import com.davils.kiro.ui.motion.fixture.rendererOf
import com.davils.kiro.ui.motion.fixture.resolvedIn
import com.davils.kiro.ui.motion.fixture.textMeasurer
import com.davils.kiro.ui.motion.fixture.valueChecks
import com.davils.kiro.ui.motion.input.ArtInputs
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.seconds

private const val POINTER_X: Float = 160f
private const val POINTER_Y: Float = 100f

class SwarmArtTest : FunSpec({
    val theme = Theme.light()
    val style = defaultSwarmArtStyle(theme)
    val state = SwarmState(ring())
    val base = SwarmArt(state).print()

    artChecks(
        ArtCase(
            name = "swarm",
            art = SwarmArt(state),
            changed = SwarmArt(state = state, style = style.copy(dotRadius = 6.dp)),
            recolored = SwarmArt(state = state, style = style.copy(colors = listOf(Color.Red, Color.Blue))),
        ),
    )

    valueChecks(
        ValueCase(
            name = "SwarmArt",
            value = SwarmArt(state = state, style = style),
            copy = SwarmArt(state = state, style = style).copy(),
            changed = SwarmArt(state),
        ),
    )
    valueChecks(
        ValueCase(
            name = "SwarmArtStyle",
            value = style,
            copy = style.copy(),
            changed = style.copy(symbols = "x"),
        ),
    )
    valueChecks(
        ValueCase(name = "SwarmFigure", value = ring(), copy = ring().copy(), changed = ring().copy(yaw = 1f)),
    )
    val point = SwarmPoint(x = 0f, y = 0f)
    valueChecks(ValueCase(name = "SwarmPoint", value = point, copy = point.copy(), changed = point.copy(z = 1f)))

    test("writes its particles as the symbols of the figure and as dots without any") {
        val written = Render(textMeasurer = textMeasurer())
        val symbols = SwarmArt(state).print(written)
        val others = SwarmArt(SwarmState(ring().copy(symbols = "x"))).print(written)

        symbols shouldNotBe base
        others shouldNotBe symbols
        SwarmArt(SwarmState(ring().copy(symbols = ""))).print(written) shouldBe base
    }

    test("gives way to the pointer and comes back once it has left") {
        val calm = style.copy(sway = 0f, breath = 0f, hover = 0f, shine = 0f)
        val near = Render(inputs = ArtInputs.None.copy(pointer = Offset(x = POINTER_X, y = POINTER_Y)))
        val art = SwarmArt(state = state, style = calm)
        val untouched = art.print()
        val renderer = art.rendererOf()

        renderer.drawInto(near).fingerprint() shouldNotBe untouched
        renderer.drawInto(Render(time = later)).fingerprint() shouldBe untouched
        SwarmArt(state = state, style = calm.copy(pointerStrength = 0.dp)).print(near) shouldBe untouched
    }

    test("turns, rolls, tilts and flutters its figure") {
        val calm = style.copy(sway = 0f, breath = 0f, hover = 0f, shine = 0f)
        val at = Render(time = 1.seconds)
        val still = SwarmArt(state = SwarmState(square()), style = calm).print(at)
        val moved = listOf(
            square().copy(spin = 8.seconds),
            square().copy(roll = 8.seconds),
            square().copy(pitch = 40f),
            square().copy(flutter = 0.4f),
            square().copy(center = Offset.Zero),
            square().copy(size = 0.4f),
            square().copy(scale = 2f),
        )

        moved.forEach { figure -> SwarmArt(SwarmState(figure), calm).print(at) shouldNotBe still }
    }

    test("draws a figure without points and one beyond the edge") {
        SwarmArt(SwarmState(SwarmFigure(emptyList()))).print() shouldNotBe base
        SwarmArt(SwarmState(ring().copy(center = Offset(x = 0.5f, y = -2f)))).print() shouldNotBe base
    }

    test("draws every extreme value of its style in the middle of a flight") {
        val flying = SwarmState(ring())
        val renderer = SwarmArt(state = flying, style = style).rendererOf()
        renderer.drawInto(Render())
        flying.flyHalfway(to = square().copy(symbols = "x"))

        val written = Render(textMeasurer = textMeasurer())
        val extremes = listOf(
            style,
            style.copy(stagger = 2f),
            style.copy(stagger = -1f),
            style.copy(density = 0f),
        )
        extremes.forEach { extreme -> SwarmArt(state = flying, style = extreme).render(written) }
        renderer.drawInto(Render()).colorCount() shouldBeGreaterThan 1
    }

    test("takes its style from the components of the theme and resolves it in a composition") {
        val custom = theme.copy(
            components = theme.components.with(SwarmArtStyleKey) { _, _ ->
                SwarmArtStyles { current -> defaultSwarmArtStyle(current).copy(dotRadius = 6.dp) }
            },
        )

        SwarmArt(state).print(Render(theme = custom)) shouldNotBe base
        SwarmArtStyles.Default.resolve(theme) shouldBe style
        val resolved = resolvedIn(theme = theme) { swarmArtStyle() }
        resolved?.copy(textStyle = style.textStyle) shouldBe style
    }

    extremeChecks(name = "SwarmArt", style = style) { variant -> SwarmArt(state = state, style = variant) }
})
