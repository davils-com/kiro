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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.dial.AngleSlider
import com.davils.kiro.ui.components.dial.CircularSlider
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.rating.Rating
import com.davils.kiro.ui.components.slider.RangeSlider
import com.davils.kiro.ui.components.slider.Slider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val LOW: Float = 20f
private const val HIGH: Float = 80f
private const val SCORE: Float = 1f
private const val MIDDLE_SCORE: Float = 3f
private const val PLACE: Float = 0.7f
private const val STEPS: Int = 8
private const val STRIDE: Float = 10f

private val sliders: Map<String, @Composable (Modifier, (Any) -> Unit) -> Unit> = mapOf(
    "a slider" to { modifier, log -> Slider(value = LOW, onValueChange = log, modifier = modifier) },
    "a range slider" to { modifier, log ->
        RangeSlider(value = LOW..HIGH, onValueChange = log, modifier = modifier)
    },
)

private val planes: Map<String, @Composable (Modifier, (Any) -> Unit) -> Unit> = mapOf(
    "an angle slider" to { modifier, log -> AngleSlider(value = LOW, onValueChange = log, modifier = modifier) },
    "a circular slider" to { modifier, log -> CircularSlider(value = LOW, onValueChange = log, modifier = modifier) },
    "the area of a color picker" to { modifier, log ->
        ColorPicker(value = Color.Gray, onValueChange = log, modifier = modifier)
    },
)

private val controls = sliders + planes

private val stars: Pair<String, @Composable (Modifier, (Any) -> Unit) -> Unit> =
    "a rating" to { modifier, log -> Rating(value = SCORE, onValueChange = log, modifier = modifier) }

private fun TouchInjectionScope.drag(stride: Offset) {
    down(Offset(x = width * PLACE, y = minOf(a = height / 2f, b = 60f)))
    repeat(STEPS) { moveBy(stride) }
    up()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.touch(page: ScrollingPage, gesture: TouchInjectionScope.() -> Unit) {
    setContent { page.Show() }
    onNodeWithTag(TAG).performTouchInput(gesture)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class TouchGripTest : FunSpec({
    (controls + stars).forEach { (name, content) ->
        test("a finger that scrolls the page over $name leaves the value alone") {
            val page = ScrollingPage(content)
            runComposeUiTest { touch(page) { drag(Offset(x = 0f, y = -STRIDE)) } }

            page.changes.shouldBeEmpty()
            page.scroll.value shouldBeGreaterThan 0
        }

        test("a tap with a finger on $name sets the value") {
            val page = ScrollingPage(content)
            runComposeUiTest { touch(page) { click(Offset(x = width * PLACE, y = minOf(a = height / 2f, b = 60f))) } }

            page.changes.shouldNotBeEmpty()
            page.scroll.value shouldBe 0
        }
    }

    controls.forEach { (name, content) ->
        test("a finger that is drawn sideways over $name sets the value") {
            val page = ScrollingPage(content)
            runComposeUiTest { touch(page) { drag(Offset(x = -STRIDE, y = 0f)) } }

            page.changes.shouldNotBeEmpty()
            page.scroll.value shouldBe 0
        }

        test("the mouse sets the value of $name as soon as it is pressed") {
            val page = ScrollingPage(content)
            runComposeUiTest {
                setContent { page.Show() }
                onNodeWithTag(TAG).performMouseInput {
                    moveTo(Offset(x = width * PLACE, y = minOf(a = height / 2f, b = 60f)))
                    press()
                }
                waitForIdle()
                page.changes.shouldNotBeEmpty()
            }
        }
    }

    planes.forEach { (name, content) ->
        test("a finger that is drawn upwards over $name sets the value where nothing scrolls") {
            val page = ScrollingPage(content = content, isScrolling = false)
            runComposeUiTest { touch(page) { drag(Offset(x = 0f, y = -STRIDE)) } }

            page.changes.shouldNotBeEmpty()
        }
    }

    test("an upright slider takes a finger that is drawn along it and keeps the page still") {
        val page = ScrollingPage({ modifier, log ->
            Slider(
                value = LOW,
                onValueChange = log,
                modifier = modifier.height(200.dp),
                orientation = Orientation.Vertical,
            )
        })
        runComposeUiTest { touch(page) { drag(Offset(x = 0f, y = -STRIDE)) } }

        page.changes.shouldNotBeEmpty()
        page.scroll.value shouldBe 0
    }

    test("a rating takes a whole click with the main button only") {
        val page = ScrollingPage(stars.second)
        runComposeUiTest {
            setContent { page.Show() }
            onNodeWithTag(TAG).performMouseInput {
                rightClick()
                moveTo(center)
                press(MouseButton.Primary)
                moveTo(Offset(x = width / 2f, y = height * 3f))
                release(MouseButton.Primary)
            }
            waitForIdle()
            page.changes.shouldBeEmpty()
            onNodeWithTag(TAG).performMouseInput { click() }
            waitForIdle()
        }

        page.changes shouldBe listOf(MIDDLE_SCORE)
    }
})
