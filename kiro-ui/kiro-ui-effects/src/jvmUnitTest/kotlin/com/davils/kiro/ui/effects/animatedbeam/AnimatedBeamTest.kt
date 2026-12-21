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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val PERIOD: Long = 1_000L
private const val PERIOD_DURATIONS: Int = 10
private const val QUARTER: Long = 250L
private const val MIDDLE_Y: Int = 30
private const val START_X: Int = 40
private const val END_X: Int = 160
private const val NEAR_START: Int = 50
private const val NEAR_END: Int = 150

private val tokens: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showBeam(
    theme: Theme = animated,
    isReversed: Boolean = false,
    playback: EffectPlayback = EffectPlayback(),
    style: (AnimatedBeamStyle) -> AnimatedBeamStyle = { current -> current },
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            val from = rememberBeamAnchor()
            val to = rememberBeamAnchor()
            val looks = animatedBeamStyle().copy(
                trackColor = Color.Red,
                beamColor = Color.Blue,
                curvature = 0f,
                period = PERIOD.milliseconds,
                length = 0.25f,
            )
            Box(modifier = Modifier.size(width = 200.dp, height = 60.dp).testTag(TAG)) {
                AnimatedBeam(
                    from = from,
                    to = to,
                    modifier = Modifier.matchParentSize(),
                    isReversed = isReversed,
                    playback = playback,
                    style = style(looks),
                )
                Box(modifier = Modifier.align(Alignment.CenterStart).size(20.dp).beamAnchor(from))
                Box(modifier = Modifier.align(Alignment.CenterEnd).size(20.dp).beamAnchor(to))
            }
        }
    }
    mainClock.advanceTimeBy(QUARTER)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.colorAt(x: Int): Color = onNodeWithTag(TAG).colorAt(x = x, y = MIDDLE_Y)

@OptIn(ExperimentalTestApi::class)
class AnimatedBeamTest : FunSpec({
    test("the default style takes its strokes, its colors and its period from the theme") {
        val style = defaultAnimatedBeamStyle(tokens)
        style.trackColor shouldBe tokens.colors.stroke.default
        style.trackWidth shouldBe tokens.borders.thick
        style.beamColor shouldBe tokens.colors.accent.solid
        style.beamWidth shouldBe tokens.borders.thick
        style.period shouldBe tokens.motion.durations.long * PERIOD_DURATIONS
    }

    test("draws the track between the centers of its anchors and a beam near the start") {
        runComposeUiTest {
            showBeam()
            colorAt(x = END_X) shouldBe Color.Red
            colorAt(x = START_X) shouldBe Color.Blue
            colorAt(x = NEAR_END) shouldBe Color.Red
        }
    }

    test("moves the beam along the track and starts over") {
        runComposeUiTest {
            showBeam()
            mainClock.advanceTimeBy(PERIOD / 2)
            colorAt(x = START_X) shouldBe Color.Red
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
        }
    }

    test("travels from the end while it is reversed") {
        runComposeUiTest {
            showBeam(isReversed = true)
            colorAt(x = END_X) shouldBe Color.Blue
            colorAt(x = NEAR_START) shouldBe Color.Red
        }
    }

    test("shows only the track while the motion is reduced") {
        runComposeUiTest {
            showBeam(theme = reducedMotion)
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBe 0
            colorAt(x = START_X) shouldBe Color.Red
        }
    }

    test("stays where it is while it is paused") {
        runComposeUiTest {
            val playback = EffectPlayback()
            showBeam(playback = playback)
            playback.pause()
            mainClock.advanceTimeBy(PERIOD / 2)
            colorAt(x = START_X) shouldBe Color.Blue
        }
    }

    test("waits for a changed delay and shows a changed width") {
        runComposeUiTest {
            showBeam(style = { current -> current.copy(delay = PERIOD.milliseconds) })
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBe 0
        }
        runComposeUiTest {
            showBeam(style = { current -> current.copy(trackWidth = 10.dp) })
            onNodeWithTag(TAG).colorAt(x = NEAR_END, y = MIDDLE_Y + 4) shouldBe Color.Red
        }
    }
})
