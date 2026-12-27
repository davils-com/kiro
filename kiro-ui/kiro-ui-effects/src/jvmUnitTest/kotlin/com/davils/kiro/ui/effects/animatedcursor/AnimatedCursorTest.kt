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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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

private const val LABEL: String = "Open"
private const val OTHER: String = "Close"
private const val STEP: Long = 1_000L
private const val QUARTER: Long = 250L
private const val TRAVEL_DURATIONS: Int = 4
private const val DWELL_DURATIONS: Int = 3
private const val FIRST: Int = 55
private const val MIDDLE: Int = 105
private const val SECOND: Int = 155

private val tokens: Theme = Theme.light()

private val stops: List<CursorStop> = listOf(
    CursorStop(x = 0.25f, y = 0.25f, label = LABEL),
    CursorStop(x = 0.75f, y = 0.75f, isClick = true),
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showCursor(
    theme: Theme = animated,
    playback: EffectPlayback = EffectPlayback(),
    isDrawn: Boolean = false,
    style: (AnimatedCursorStyle) -> AnimatedCursorStyle = { current -> current },
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            val looks = animatedCursorStyle().copy(
                travel = STEP.milliseconds,
                dwell = STEP.milliseconds,
                click = (STEP / 2).milliseconds,
                easing = LinearEasing,
                pointerColor = Color.Red,
                labelColor = Color.Blue,
                clickColor = Color.Green,
            )
            val area = Modifier.size(200.dp).testTag(TAG)
            val changed = style(looks)
            when (isDrawn) {
                true -> {
                    AnimatedCursor(stops = stops, modifier = area, playback = playback, style = changed)
                }

                false -> {
                    AnimatedCursor(stops = stops, modifier = area, playback = playback, style = changed) {
                        Box(modifier = Modifier.size(10.dp).background(Color.Red))
                    }
                }
            }
        }
    }
    mainClock.advanceTimeBy(QUARTER)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.isAt(position: Int): Boolean =
    onNodeWithTag(TAG).colorAt(x = position, y = position) == Color.Red

@OptIn(ExperimentalTestApi::class)
class AnimatedCursorTest : FunSpec({
    test("goes to the stops of a list it watches when they change") {
        val live = mutableStateListOf(stops.first())
        runComposeUiTest {
            setContent {
                Themed { AnimatedCursor(stops = live, modifier = Modifier.size(200.dp), playback = EffectPlayback()) }
            }

            waitForIdle()
            onNodeWithText(text = LABEL, useUnmergedTree = true).assertExists()
            live[0] = CursorStop(x = 0.5f, y = 0.5f, label = OTHER)
            waitForIdle()
            onNodeWithText(text = OTHER, useUnmergedTree = true).assertExists()
        }
    }

    test("the default style takes its sizes, its colors and its durations from the theme") {
        val style = defaultAnimatedCursorStyle(tokens)
        style.pointerSize shouldBe tokens.sizes.md.icon
        style.pointerColor shouldBe tokens.colors.accent.solid
        style.labelColor shouldBe tokens.colors.accent.solid
        style.labelContentColor shouldBe tokens.colors.accent.onSolid
        style.clickWidth shouldBe tokens.borders.thick
        style.travel shouldBe tokens.motion.durations.long * TRAVEL_DURATIONS
        style.dwell shouldBe tokens.motion.durations.long * DWELL_DURATIONS
        style.easing shouldBe tokens.motion.easings.standard
    }

    test("rests at the first stop with its label, travels and rests at the next") {
        runComposeUiTest {
            showCursor()
            isAt(FIRST) shouldBe true
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            mainClock.advanceTimeBy(STEP + STEP / 2 - QUARTER)
            isAt(MIDDLE) shouldBe true
            mainClock.advanceTimeBy(STEP)
            isAt(SECOND) shouldBe true
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBe 0
        }
    }

    test("clicks at a stop that asks for it") {
        runComposeUiTest {
            showCursor()
            mainClock.advanceTimeBy(STEP * 2)
            onNodeWithTag(TAG).countOf(Color.Green) shouldBeGreaterThan 0
        }
    }

    test("stands at the first stop while the motion is reduced or the playback is paused") {
        runComposeUiTest {
            showCursor(theme = reducedMotion)
            mainClock.advanceTimeBy(STEP * 2)
            isAt(FIRST) shouldBe true
        }
        runComposeUiTest {
            val playback = EffectPlayback(isPlaying = false)
            showCursor(playback = playback)
            mainClock.advanceTimeBy(STEP * 2)
            isAt(FIRST) shouldBe true
        }
    }

    test("draws an arrow by default in a changed color and hides itself from a screen reader") {
        runComposeUiTest {
            showCursor(isDrawn = true)
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
            onAllNodesWithText(LABEL).fetchSemanticsNodes().size shouldBe 0
        }
        runComposeUiTest {
            showCursor(isDrawn = true, style = { current -> current.copy(pointerColor = Color.Yellow) })
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
            onNodeWithTag(TAG).countOf(Color.Yellow) shouldBeGreaterThan 0
        }
    }
})
