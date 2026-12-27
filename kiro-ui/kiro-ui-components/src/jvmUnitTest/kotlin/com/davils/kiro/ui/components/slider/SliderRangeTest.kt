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

package com.davils.kiro.ui.components.slider

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.rating.Rating
import com.davils.kiro.ui.components.rating.RatingDisplay
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private val thumbs: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

@OptIn(ExperimentalTestApi::class)
class SliderRangeTest : FunSpec({
    test("a slider without a value to choose shows itself and rests") {
        val changes = runLoggingComposeUiTest<Float> { log ->
            setContent {
                Themed {
                    Slider(value = 5f, onValueChange = log, modifier = Modifier.testTag(TAG), valueRange = 0f..-1f)
                }
            }

            onNodeWithTag(TAG).performMouseInput { click() }
            onNodeWithTag(TAG).performKeyInput { pressKey(Key.DirectionRight) }
            waitForIdle()
        }

        changes.shouldBeEmpty()
    }

    test("a slider shows the start of its range for a value that is no number") {
        val changes = runLoggingComposeUiTest<Float> { log ->
            setContent { Themed { Slider(value = Float.NaN, onValueChange = log, valueRange = 10f..20f) } }

            val thumb = onAllNodes(thumbs)[0]
            thumb.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current shouldBe 10f
            thumb.requestFocus()
            thumb.performKeyInput { pressKey(Key.DirectionRight) }
            waitForIdle()
        }

        changes.single().shouldBe(expected = 11f)
    }

    test("a rating shows no star for a score that is no number and for no stars at all") {
        val changes = runLoggingComposeUiTest<Float> { log ->
            setContent {
                Themed {
                    Column {
                        RatingDisplay(value = Float.NaN)
                        RatingDisplay(value = 1f, max = -1)
                        Rating(value = 1f, onValueChange = log, max = -1)
                        Rating(value = Float.NaN, onValueChange = log, modifier = Modifier.testTag(TAG))
                    }
                }
            }

            val node = onNodeWithTag(TAG).fetchSemanticsNode()
            node.config[SemanticsProperties.ProgressBarRangeInfo].current shouldBe 0f
        }

        changes.shouldBeEmpty()
    }
})
