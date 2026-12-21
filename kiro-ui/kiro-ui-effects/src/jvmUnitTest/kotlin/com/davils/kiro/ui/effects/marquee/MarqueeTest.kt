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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val TILE: String = "tile"
private const val SECOND: Long = 1_000L
private const val GAP_STEPS: Float = 8f
private const val SPEED_STEPS: Float = 10f
private const val PROBE: Int = 55

private val still: Theme = Theme.light().let { theme -> theme.copy(motion = theme.motion.copy(isReduced = true)) }

@OptIn(ExperimentalTestApi::class)
private fun marquee(
    theme: Theme = animated,
    orientation: Orientation = Orientation.Horizontal,
    isReversed: Boolean = false,
    playback: EffectPlayback = EffectPlayback(),
    style: (MarqueeStyle) -> MarqueeStyle = { current -> current },
    check: suspend ComposeUiTest.() -> Unit,
) = runComposeUiTest {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            Marquee(
                modifier = Modifier.size(200.dp).testTag(TAG),
                orientation = orientation,
                isReversed = isReversed,
                playback = playback,
                style = style(marqueeStyle()),
            ) { Box(modifier = Modifier.size(40.dp).background(Color.Red).testTag(TILE)) }
        }
    }
    mainClock.advanceTimeBy(SECOND)
    check()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.leftOfTile(): Dp = onNodeWithTag(TILE).getUnclippedBoundsInRoot().left

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.topOfTile(): Dp = onNodeWithTag(TILE).getUnclippedBoundsInRoot().top

@OptIn(ExperimentalTestApi::class)
class MarqueeTest : FunSpec({
    test("the default style derives its gap and its speed from the spacing") {
        val theme = Theme.light()
        val style = defaultMarqueeStyle(theme)
        style.gap shouldBe theme.spacing(GAP_STEPS)
        style.speed shouldBe theme.spacing(SPEED_STEPS)
        style.isRestedWhenEngaged shouldBe true
    }

    test("fills the row it is given and takes the height of its content") {
        marquee {
            onNodeWithTag(TAG).assertWidthIsEqualTo(200.dp)
            onNodeWithTag(TAG).assertHeightIsEqualTo(200.dp)
        }
        runComposeUiTest {
            setContent {
                Themed {
                    Box(modifier = Modifier.width(300.dp)) {
                        Marquee(modifier = Modifier.testTag(TAG)) { Box(modifier = Modifier.size(40.dp)) }
                    }
                }
            }
            onNodeWithTag(TAG).assertWidthIsEqualTo(300.dp)
            onNodeWithTag(TAG).assertHeightIsEqualTo(40.dp)
        }
    }

    test("moves its content towards the start and repeats it behind") {
        marquee {
            leftOfTile() shouldBeLessThan 0.dp
            val before = leftOfTile()
            mainClock.advanceTimeBy(SECOND)
            leftOfTile() shouldNotBeSameAs before
        }
    }

    test("moves reversed content towards the end") {
        marquee(isReversed = true) {
            val before = leftOfTile()
            mainClock.advanceTimeBy(SECOND / 2)
            leftOfTile() shouldBeGreaterThan before
        }
    }

    test("moves the content of a column upwards and takes the height it is given") {
        marquee(orientation = Orientation.Vertical) {
            topOfTile() shouldBeLessThan 0.dp
            leftOfTile() shouldBe 0.dp
        }
        runComposeUiTest {
            setContent {
                Themed {
                    Box(modifier = Modifier.height(300.dp)) {
                        Marquee(modifier = Modifier.testTag(TAG), orientation = Orientation.Vertical) {
                            Box(modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
            onNodeWithTag(TAG).assertHeightIsEqualTo(300.dp)
            onNodeWithTag(TAG).assertWidthIsEqualTo(40.dp)
        }
    }

    test("rests while the motion is reduced") {
        marquee(theme = still) {
            leftOfTile() shouldBe 0.dp
        }
    }

    test("stops and goes on with its playback") {
        val playback = EffectPlayback()
        marquee(playback = playback) {
            playback.pause()
            mainClock.advanceTimeBy(SECOND)
            val rested = leftOfTile()
            mainClock.advanceTimeBy(SECOND)
            leftOfTile() shouldBe rested
            playback.play()
            mainClock.advanceTimeBy(SECOND)
            leftOfTile() shouldNotBeSameAs rested
        }
    }

    test("rests while the pointer is over it, unless its style says otherwise") {
        marquee {
            onNodeWithTag(TAG).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(SECOND)
            val rested = leftOfTile()
            mainClock.advanceTimeBy(SECOND)
            leftOfTile() shouldBe rested
        }
        marquee(style = { style -> style.copy(isRestedWhenEngaged = false) }) {
            onNodeWithTag(TAG).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(SECOND)
            val moving = leftOfTile()
            mainClock.advanceTimeBy(SECOND / 2)
            leftOfTile() shouldNotBeSameAs moving
        }
    }

    test("shows a changed gap between the repetitions") {
        marquee(theme = still, style = { style -> style.copy(gap = 0.dp) }) {
            onNodeWithTag(TAG).colorAt(x = PROBE, y = 1) shouldBe Color.Red
        }
        marquee(theme = still, style = { style -> style.copy(gap = 30.dp) }) {
            (onNodeWithTag(TAG).colorAt(x = PROBE, y = 1) == Color.Red) shouldBe false
        }
    }
})

private infix fun Dp.shouldNotBeSameAs(other: Dp) {
    (this == other) shouldBe false
}
