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

package com.davils.kiro.ui.components.primitive.slot

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.input.Input
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "First"
private const val SECOND: String = "Second"

private fun titled(name: String): SemanticsMatcher = SemanticsMatcher("is a pane titled $name") { node ->
    node.config.getOrNull(SemanticsProperties.PaneTitle) == name
}

private fun described(name: String): SemanticsMatcher = SemanticsMatcher("is described with $name") { node ->
    val texts = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
    texts.any { text -> name in text && FIRST !in text }
}

@OptIn(ExperimentalTestApi::class)
class SlotTest : FunSpec({
    test("the last holder counts, whatever leaves before it, and the one before it takes over again") {
        val slot = Slot<String>()
        val [first, second] = listOf(FIRST, SECOND).map(::mutableStateOf)

        slot.isTaken shouldBe false
        slot.take(first)
        slot.take(second)
        slot.current shouldBe SECOND
        slot.all shouldBe listOf(FIRST, SECOND)
        slot.leave(first)
        slot.current shouldBe SECOND
        slot.take(first)
        slot.leave(first)
        slot.current shouldBe SECOND
        "$slot" shouldBe "Slot(holders=1)"
        slot.leave(second)
        slot.current shouldBe null
    }

    test("a holder changes what it holds without losing its place") {
        val slot = Slot<String>()
        var name by mutableStateOf(FIRST)

        runComposeUiTest {
            setContent {
                Held(slot = slot, value = name)
                Held(slot = slot, value = SECOND)
            }
            waitForIdle()
            name = "Third"
            waitForIdle()
            slot.all shouldBe listOf("Third", SECOND)
        }
        slot.isTaken shouldBe false
    }

    test("a dialog keeps the title that takes the place of another one") {
        var isFirst by mutableStateOf(true)
        var isSecond by mutableStateOf(false)

        runComposeUiTest {
            setContent {
                Themed(theme = reducedMotion) {
                    Dialog(open = true, onOpenChange = {}) {
                        if (isFirst) DialogTitle(text = FIRST)
                        if (isSecond) DialogTitle(text = SECOND)
                    }
                }
            }
            onNode(titled(FIRST)).assertExists()
            isSecond = true
            waitForIdle()
            isFirst = false
            waitForIdle()
            onNode(titled(SECOND)).assertExists()
        }
    }

    test("a field keeps the label and the error that take the place of others") {
        var isFirst by mutableStateOf(true)
        var isSecond by mutableStateOf(false)

        runComposeUiTest {
            setContent {
                Themed {
                    Field(isInvalid = true) {
                        if (isFirst) FieldLabel(text = FIRST)
                        if (isSecond) FieldLabel(text = SECOND)
                        Input(value = "", onValueChange = {})
                        if (isFirst) FieldError(messages = listOf(FIRST))
                        if (isSecond) FieldError(messages = listOf("Too short"))
                    }
                }
            }
            isSecond = true
            waitForIdle()
            isFirst = false
            waitForIdle()
            onNode(described("$SECOND, ")).assertExists()
            onNode(described(", Too short")).assertExists()
        }
    }
})
