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

package com.davils.kiro.ui.components.primitive.number

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.dial.AngleSlider
import com.davils.kiro.ui.components.dial.CircularSlider
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.progress.CircularProgress
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.components.rating.Rating
import com.davils.kiro.ui.components.rating.RatingDisplay
import com.davils.kiro.ui.components.slider.Slider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val MAX: Float = 5f
private const val HALF: Float = 0.5f
private const val HUNDRED: Float = 100f

private val unknown = listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.range(): ProgressBarRangeInfo {
    val info = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
    return onNode(info).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
}

@OptIn(ExperimentalTestApi::class)
private fun shown(content: @Composable (Float) -> Unit): List<Float> {
    val shown = mutableListOf<Float>()
    runComposeUiTest {
        var value by mutableFloatStateOf(unknown.first())
        setContent { Themed(reducedMotion) { content(value) } }
        unknown.forEach { next ->
            value = next
            waitForIdle()
            shown += range().current
        }
    }
    return shown
}

@OptIn(ExperimentalTestApi::class)
class UnknownNumberTest : FunSpec({
    context("a value that is not a finite number") {
        test("puts a slider at an end of its range") {
            shown { value -> Slider(value = value, onValueChange = {}, valueRange = 0f..MAX) }
                .shouldContainExactly(0f, MAX, 0f)
        }

        test("puts the dials at an end of their range") {
            shown { value -> CircularSlider(value = value, onValueChange = {}) } shouldBe listOf(0f, HUNDRED, 0f)
            shown { value -> AngleSlider(value = value, onValueChange = {}) }
                .all { angle -> angle.isFinite() } shouldBe true
        }

        test("shows a rating without stars or with all of them") {
            shown { value -> Rating(value = value, onValueChange = {}) } shouldBe listOf(0f, MAX, 0f)
            runComposeUiTest {
                setContent { Themed { unknown.forEach { value -> RatingDisplay(value = value) } } }
                onAllNodes(isRoot()).assertCountEquals(1)
            }
        }
    }

    context("a progress without a number") {
        test("is an unknown progress") {
            runComposeUiTest {
                var value by mutableFloatStateOf(Float.NaN)
                setContent { Themed(reducedMotion) { Progress(value = value) } }
                range() shouldBe ProgressBarRangeInfo.Indeterminate
                value = HALF
                waitForIdle()
                range().current shouldBe HALF
            }
            runComposeUiTest {
                setContent { Themed(reducedMotion) { CircularProgress(value = Float.NaN) } }
                range() shouldBe ProgressBarRangeInfo.Indeterminate
            }
        }
    }
})
