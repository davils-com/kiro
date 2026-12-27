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

package com.davils.kiro.ui.ai.picker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.modelselector.ModelOption
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "Model 1"
private const val ATLAS: String = "Atlas"
private const val BREEZE: String = "Breeze"
private const val COBALT: String = "Cobalt"
private const val LOCAL: String = "Local A"
private const val QUILL: String = "Quill"
private const val STEPS: Int = 12
private const val MANY: Int = 40

private fun modelsOf(labels: List<String>): List<ModelOption> =
    labels.map { label -> ModelOption(id = label, label = label, group = "All") }

private fun manyModels(): List<ModelOption> = modelsOf(List(MANY) { index -> "Model ${index + 1}" })

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.row(label: String): SemanticsNodeInteraction = onNode(isSelectable() and hasText(label))

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.restOn(label: String) {
    row(label).performMouseInput {
        moveTo(center)
        moveTo(center + Offset(x = 4f, y = 0f))
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key, times: Int = 1) {
    repeat(times) {
        onNode(hasSetTextAction()).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
class PickerDialogTest : FunSpec({
    context("a resting pointer") {
        test("does not take the highlight from the arrow keys when the list scrolls under it") {
            val picking = Picking(manyModels())
            runComposeUiTest {
                picking.showIn(this)
                restOn(FIRST)
                press(key = Key.DirectionDown, times = STEPS)
                press(key = Key.Enter)
            }

            picking.picked shouldBe listOf("Model ${STEPS + 1}")
        }

        test("does not take the highlight from the first hit when the list is filtered under it") {
            val names = listOf(ATLAS, BREEZE, LOCAL, COBALT, "Local B", "Local C")
            names.forEach { name ->
                val picking = Picking(modelsOf(names))
                runComposeUiTest {
                    picking.showIn(this)
                    restOn(name)
                    onNode(hasSetTextAction()).performTextInput("local")
                    waitForIdle()
                    press(key = Key.Enter)
                }

                picking.picked shouldBe listOf(LOCAL)
            }
        }

        test("takes the highlight once it moves") {
            val picking = Picking(modelsOf(listOf(ATLAS, BREEZE, COBALT)))
            runComposeUiTest {
                picking.showIn(this)
                restOn(COBALT)
                press(key = Key.Enter)
            }

            picking.picked shouldBe listOf(COBALT)
        }
    }

    context("enter") {
        test("chooses a hit of the text that was typed, also before the next frame") {
            val picking = Picking(modelsOf(listOf(ATLAS, QUILL)))
            runComposeUiTest {
                picking.showIn(this)
                val field = onNode(hasSetTextAction())
                field.performTextInput("")
                mainClock.autoAdvance = false
                field.performTextInput("quill")
                field.performKeyInput { pressKey(Key.Enter) }
            }

            picking.picked shouldBe listOf(QUILL)
        }
    }

    context("a press") {
        test("chooses no model that was put in front before the release") {
            val picking = Picking(manyModels())
            runComposeUiTest {
                picking.showIn(this)
                row(FIRST).performMouseInput {
                    moveTo(center)
                    press()
                }
                picking.models = modelsOf(listOf("Zephyr")) + manyModels()
                waitForIdle()
                row(FIRST).performMouseInput { release() }
                waitForIdle()
            }

            picking.picked - FIRST shouldBe emptyList()
        }
    }
})
