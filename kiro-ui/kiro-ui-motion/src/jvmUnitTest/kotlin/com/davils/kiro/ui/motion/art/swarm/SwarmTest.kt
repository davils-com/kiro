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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.fixture.TAG
import com.davils.kiro.ui.motion.fixture.Themed
import com.davils.kiro.ui.motion.fixture.fingerprint
import com.davils.kiro.ui.motion.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SIDE: Int = 160
private const val SOON: Long = 200L
private const val ARRIVED: Long = 3_000L
private const val CONTENT: String = "Welcome"

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.picture(): Int {
    val image = onNodeWithTag(TAG).captureToImage()
    return image.fingerprint()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.cornerColor(): Color {
    val picture = onNodeWithTag(TAG).captureToImage()
    return picture.toPixelMap()[1, 1]
}

class SwarmTest : FunSpec({
    fun ComposeUiTest.showSwarm(theme: Theme, figure: () -> SwarmFigure): List<SwarmFigure> {
        val arrived = mutableListOf<SwarmFigure>()
        mainClock.autoAdvance = false
        setContent {
            Themed(theme = theme) {
                Swarm(
                    figure = figure(),
                    modifier = Modifier.testTag(TAG).size(SIDE.dp),
                    onArrive = { shown -> arrived += shown },
                ) { BasicText(CONTENT) }
            }
        }
        mainClock.advanceTimeByFrame()
        return arrived
    }

    test("flies to a new figure and tells when it has arrived") {
        runComposeUiTest {
            val figure = mutableStateOf(ring())
            val arrived = showSwarm(theme = Theme.light(), figure = figure::value)
            val before = picture()

            figure.value = square()
            mainClock.advanceTimeBy(SOON)
            picture() shouldNotBe before
            arrived shouldContainExactly listOf(ring())
            mainClock.advanceTimeBy(ARRIVED)
            arrived shouldContainExactly listOf(ring(), square())
        }
    }

    test("shows a new figure at once while the motion is reduced") {
        runComposeUiTest {
            val figure = mutableStateOf(ring())
            val arrived = showSwarm(theme = reducedMotion, figure = figure::value)

            figure.value = square()
            mainClock.advanceTimeBy(SOON)
            val soon = picture()
            arrived shouldContainExactly listOf(ring(), square())
            mainClock.advanceTimeBy(ARRIVED)
            picture() shouldBe soon
        }
    }

    test("covers what lies behind it unless its background is transparent") {
        runComposeUiTest {
            mainClock.autoAdvance = false
            val background = mutableStateOf<Color?>(null)
            setContent {
                Themed(theme = Theme.light()) {
                    Box(modifier = Modifier.testTag(TAG).size(SIDE.dp).background(Color.Red)) {
                        Swarm(
                            figure = SwarmFigure(emptyList()),
                            modifier = Modifier.fillMaxSize(),
                            background = background.value,
                        )
                    }
                }
            }
            mainClock.advanceTimeByFrame()
            cornerColor() shouldNotBe Color.Red
            background.value = Color.Transparent
            mainClock.advanceTimeByFrame()
            cornerColor() shouldBe Color.Red
        }
    }

    test("shows its content") {
        runComposeUiTest {
            showSwarm(theme = Theme.light(), figure = ::ring)
            onNodeWithText(CONTENT).assertIsDisplayed()
        }
    }
})
