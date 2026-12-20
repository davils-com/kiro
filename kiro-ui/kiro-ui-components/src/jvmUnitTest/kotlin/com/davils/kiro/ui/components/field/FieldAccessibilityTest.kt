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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.components.field

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputotp.InputOtp
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupItem
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.slider.Slider
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.core.accessibility.Urgency
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LABEL: String = "E-mail"

private const val PLAN: String = "Plan"

private const val TERMS: String = "Terms"

private const val GROUP: String = "group"

private const val PROBLEM: String = "This address is taken."

private const val OUTSIDE: Float = -3f

class FieldAccessibilityTest : FunSpec({
    context("a field") {
        test("says its label, what is wrong and its description with the control") {
            var isInvalid by mutableStateOf(false)
            announcing(content = {
                Field(isInvalid = isInvalid, isRequired = true) {
                    FieldLabel(text = LABEL)
                    Input(value = "ada", onValueChange = {}, modifier = Modifier.testTag(TAG), isInvalid = isInvalid)
                    FieldDescription(text = "For your invoices.")
                    if (isInvalid) FieldError(messages = listOf(PROBLEM, PROBLEM))
                }
            }) { announcer ->
                val control = onNodeWithTag(TAG)
                control.fetchSemanticsNode().spoken shouldBe "E-mail, required, For your invoices."
                onNodeWithText("E-mail *").assertExists()
                isInvalid = true
                waitForIdle()
                val broken = control.fetchSemanticsNode()
                broken.spoken shouldBe "E-mail, required, This address is taken., For your invoices."
                broken.config[SemanticsProperties.Error] shouldBe PROBLEM
                announcer.announcements shouldBe listOf(PROBLEM to Urgency.Assertive)
                findings() shouldBe emptyList()
            }
        }

        test("says that a control is wrong when no message says why") {
            announcing(content = {
                Input(
                    value = "",
                    onValueChange = {},
                    modifier = Modifier.testTag(TAG),
                    placeholder = "Search",
                    isInvalid = true,
                )
            }) {
                onNodeWithTag(TAG).fetchSemanticsNode().spoken shouldBe "Search, invalid"
            }
        }

        test("leaves the name to the one the application gives") {
            announcing(content = {
                Field {
                    FieldLabel(text = LABEL)
                    Input(
                        value = "",
                        onValueChange = {},
                        modifier = Modifier.testTag(TAG).semantics { contentDescription = "Own" },
                    )
                }
            }) {
                onNodeWithTag(TAG).fetchSemanticsNode().spoken shouldBe "Own"
            }
        }

        test("moves the focus to the control when its label or its title is clicked") {
            announcing(content = {
                Column {
                    Field {
                        FieldLabel(text = LABEL)
                        Input(value = "", onValueChange = {}, modifier = Modifier.testTag(TAG))
                    }
                    Field {
                        FieldTitle(text = PLAN)
                        Input(value = "", onValueChange = {}, modifier = Modifier.testTag(PLAN))
                    }
                    FieldTitle(text = "alone")
                }
            }) {
                onNodeWithText(LABEL).performClick()
                onNodeWithTag(TAG).assertIsFocused()
                onNodeWithText(PLAN).performClick()
                onNodeWithTag(PLAN).assertIsFocused()
                onNodeWithTag(PLAN).fetchSemanticsNode().spoken shouldBe PLAN
            }
        }

        test("names every kind of control") {
            announcing(content = {
                Column {
                    Field {
                        FieldLabel(text = "Fruit")
                        Select(
                            selected = "a",
                            onSelectedChange = {},
                            modifier = Modifier.testTag("select"),
                        ) { option(value = "a", label = "Apple") }
                    }
                    Field {
                        FieldLabel(text = "Volume")
                        Slider(value = 1f, onValueChange = {})
                    }
                    Field {
                        FieldLabel(text = "Code")
                        InputOtp(value = "", onValueChange = {}, length = 4)
                    }
                    Field {
                        FieldLabel(text = "Address")
                        InputGroup { input(value = "", onValueChange = {}) }
                    }
                    Field {
                        FieldLabel(text = PLAN)
                        RadioGroup(selected = "a", onSelectedChange = {}, modifier = Modifier.testTag(GROUP)) {
                            LabelledControl(label = "Small") { RadioGroupItem(value = "a") }
                        }
                    }
                }
            }) {
                findings() shouldBe emptyList()
                onNodeWithTag(GROUP).fetchSemanticsNode().spoken shouldBe PLAN
            }
        }
    }

    context("a control with a label beside it") {
        test("is named by the label and used by a click on it, unless it is disabled") {
            var isChecked by mutableStateOf(false)
            var isOn by mutableStateOf(false)
            announcing(content = {
                Column {
                    LabelledControl(label = TERMS) {
                        Checkbox(isChecked, { checked -> isChecked = checked }, Modifier.testTag(TAG))
                    }
                    LabelledControl(label = "Radio") { Switch(isOn, { on -> isOn = on }, enabled = false) }
                }
            }) {
                onNodeWithTag(TAG).fetchSemanticsNode().spoken shouldBe TERMS
                onNodeWithText(TERMS).performClick()
                waitForIdle()
                isChecked shouldBe true
                onNodeWithText("Radio").performClick()
                waitForIdle()
                isOn shouldBe false
            }
        }

        test("is hit a little beside the box it draws") {
            var isChecked by mutableStateOf(false)
            announcing(content = {
                Column(modifier = Modifier.testTag("space")) {
                    Checkbox(isChecked, { checked -> isChecked = checked }, Modifier.testTag(TAG))
                    Input(value = "", onValueChange = {}, placeholder = "Space")
                }
            }) {
                onNodeWithTag(TAG).performMouseInput { click(Offset(x = width - OUTSIDE, y = center.y)) }
                waitForIdle()
                isChecked shouldBe true
                onNodeWithTag(TAG).performMouseInput { click(center) }
                waitForIdle()
                isChecked shouldBe false
            }
        }
    }
})
