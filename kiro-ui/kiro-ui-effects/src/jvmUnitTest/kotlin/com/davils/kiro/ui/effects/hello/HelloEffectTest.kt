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

package com.davils.kiro.ui.effects.hello

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import com.davils.kiro.ui.effects.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.effects.fixture.runRecordingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val DURATION: Long = 1_000L
private const val EARLY: Long = 100L
private const val HEIGHT_STEPS: Float = 20f
private const val DURATIONS: Int = 8

private val tokens: Theme = Theme.light()

private val line: HelloDrawing = HelloDrawing(width = 100f, height = 20f, strokes = listOf("M 0 10 L 100 10"))

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showHello(
    theme: () -> Theme = { animated },
    drawing: () -> HelloDrawing = { HelloDrawing.Greeting },
    playback: EffectPlayback = EffectPlayback(),
    onFinish: () -> Unit = {},
    style: (HelloEffectStyle) -> HelloEffectStyle = { current -> current },
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme()) {
            val looks = style(helloEffectStyle().copy(duration = DURATION.milliseconds, color = Color.Red))
            HelloEffect(
                modifier = Modifier.testTag(TAG),
                drawing = drawing(),
                playback = playback,
                style = looks,
                onFinish = onFinish,
            )
        }
    }
    mainClock.advanceTimeBy(EARLY)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showLine(width: Dp) {
    showHello(
        theme = { reducedMotion },
        drawing = { line },
        style = { current -> current.copy(strokeWidth = width) },
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.ink(): Int = onNodeWithTag(TAG).countOf(Color.Red)

@OptIn(ExperimentalTestApi::class)
class HelloEffectTest : FunSpec({
    test("the default style takes its height, its color and its duration from the theme") {
        val style = defaultHelloEffectStyle(tokens)
        style.height shouldBe tokens.spacing(steps = HEIGHT_STEPS)
        style.color shouldBe tokens.colors.content.strong
        style.duration shouldBe tokens.motion.durations.long * DURATIONS
        style.easing shouldBe tokens.motion.easings.ease
        style.label shouldBe "Hello"
    }

    test("writes the drawing over its duration and says when it is complete") {
        val finished = runCountingComposeUiTest { count ->
            showHello(onFinish = count)
            val early = ink()
            mainClock.advanceTimeBy(DURATION / 2)
            val middle = ink()
            mainClock.advanceTimeBy(DURATION)
            val complete = ink()
            middle shouldBeGreaterThan early
            complete shouldBeGreaterThan middle
            mainClock.advanceTimeBy(DURATION)
            ink() shouldBe complete
        }
        finished shouldBe 1
    }

    test("is complete at once while the motion is reduced and stops with its playback") {
        val finished = runCountingComposeUiTest { count ->
            showHello(theme = { reducedMotion }, onFinish = count)
            ink() shouldBeGreaterThan 0
        }
        finished shouldBe 1
        runComposeUiTest {
            val playback = EffectPlayback()
            showHello(playback = playback)
            playback.pause()
            mainClock.advanceTimeBy(EARLY)
            val rested = ink()
            mainClock.advanceTimeBy(DURATION)
            ink() shouldBe rested
        }
    }

    test("stays complete and says so once when the motion is no longer reduced") {
        val finished = runCountingComposeUiTest { count ->
            val theme = mutableStateOf(reducedMotion)
            showHello(theme = theme::value, onFinish = count)
            val complete = ink()
            theme.value = animated
            mainClock.advanceTimeBy(DURATION * 2)
            ink() shouldBe complete
        }

        finished shouldBe 1
    }

    test("writes another drawing from its start") {
        runComposeUiTest {
            val drawing = mutableStateOf(HelloDrawing.Greeting)
            showHello(drawing = drawing::value)
            mainClock.advanceTimeBy(DURATION * 2)
            drawing.value = line
            mainClock.advanceTimeBy(EARLY)
            val early = ink()
            mainClock.advanceTimeBy(DURATION)
            ink() shouldBeGreaterThan early * 2
        }
    }

    test("is a picture with its description and keeps the proportions of its drawing") {
        runComposeUiTest {
            showHello(theme = { reducedMotion }, drawing = { line })
            val node = onNodeWithTag(TAG)
            node.assertContentDescriptionEquals("Hello")
            node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
            node.assertHeightIsEqualTo(80.dp)
            node.assertWidthIsEqualTo(400.dp)
        }
    }

    test("shows a changed width of the strokes") {
        val thin = runRecordingComposeUiTest(initial = 0) { record ->
            showLine(width = 2.dp)
            record(ink())
        }
        runComposeUiTest {
            showLine(width = 8.dp)
            thin shouldBeLessThan ink()
        }
    }
})
