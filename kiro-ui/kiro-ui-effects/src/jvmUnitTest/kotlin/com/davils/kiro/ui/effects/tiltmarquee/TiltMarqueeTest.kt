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

package com.davils.kiro.ui.effects.tiltmarquee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.reducedMotion
import com.davils.kiro.ui.effects.marquee.MarqueeStyleKey
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SIDE: Int = 200
private const val TILE: Int = 50
private const val SPEED: Int = 100
private const val STEP: Long = 150L
private const val TOP: Int = 5
private const val MIDDLE: Int = 40
private const val LOWER: Int = 60
private const val COLUMNS: Int = 4
private const val GAP_STEPS: Float = 4f
private const val FIRST: Int = SIDE / 4
private const val SECOND: Int = SIDE * 3 / 4

private val tokens: Theme = Theme.light()

private val colors: List<Color> = listOf(Color.Red, Color.Blue)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showPlane(theme: Theme = animated, playback: EffectPlayback = EffectPlayback()) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            val base = tiltMarqueeStyle()
            val style = base.copy(
                track = base.track.copy(gap = TILE.dp, speed = SPEED.dp),
                columns = 2,
                gap = 0.dp,
                pitch = 0f,
                turn = 0f,
                scale = 1f,
            )
            val plane = Modifier.testTag(TAG).size(SIDE.dp)
            TiltMarquee(count = 2, modifier = plane, playback = playback, style = style) { index ->
                val look = Modifier
                    .fillMaxWidth()
                    .height(TILE.dp)
                    .background(colors[index])
                    .semantics { contentDescription = "tile $index" }
                Box(modifier = look)
            }
        }
    }
    mainClock.advanceTimeBy(1L)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.colorAt(x: Int, y: Int): Color = onNodeWithTag(TAG).colorAt(x = x, y = y)

@OptIn(ExperimentalTestApi::class)
class TiltMarqueeTest : FunSpec({
    test("the default style takes the default marquee and the spacing of the theme") {
        val style = defaultTiltMarqueeStyle(tokens)
        style.track shouldBe tokens.components.resolve(MarqueeStyleKey, tokens).resolve(tokens)
        style.columns shouldBe COLUMNS
        style.gap shouldBe tokens.spacing(steps = GAP_STEPS)
        defaultTiltMarqueeStyle(tokens) shouldBe style
    }

    test("moves the first column up and the second down") {
        runComposeUiTest {
            showPlane()
            colorAt(x = FIRST, y = MIDDLE) shouldBe Color.Red
            colorAt(x = SECOND, y = TOP) shouldBe Color.Blue
            mainClock.advanceTimeBy(STEP)
            colorAt(x = FIRST, y = TOP) shouldBe Color.Red
            (colorAt(x = FIRST, y = MIDDLE) == Color.Red) shouldBe false
            (colorAt(x = SECOND, y = TOP) == Color.Blue) shouldBe false
            colorAt(x = SECOND, y = LOWER) shouldBe Color.Blue
        }
    }

    test("rests under the pointer, while the motion is reduced and with its playback paused") {
        runComposeUiTest {
            showPlane()
            onNodeWithTag(TAG).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(STEP)
            colorAt(x = FIRST, y = MIDDLE) shouldBe Color.Red
        }
        runComposeUiTest {
            showPlane(theme = reducedMotion)
            mainClock.advanceTimeBy(STEP)
            colorAt(x = FIRST, y = MIDDLE) shouldBe Color.Red
        }
        runComposeUiTest {
            showPlane(playback = EffectPlayback(isPlaying = false))
            mainClock.advanceTimeBy(STEP)
            colorAt(x = FIRST, y = MIDDLE) shouldBe Color.Red
        }
    }

    test("composes each tile once for a screen reader") {
        runComposeUiTest {
            showPlane()
            onAllNodesWithContentDescription("tile 0").fetchSemanticsNodes().size shouldBe 1
            onAllNodesWithContentDescription("tile 1").fetchSemanticsNodes().size shouldBe 1
        }
    }
})
