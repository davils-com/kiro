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

package com.davils.kiro.ui.components.field

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupText
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val NAME: String = "Name"
private const val INNER: String = "inner"
private const val MARKED: String = "marked"
private const val SINGLE: Int = 20
private const val TERMS: String = "terms"

@OptIn(ExperimentalTestApi::class)
class FieldTest : FunSpec({
    context("styles") {
        test("space fields by 2, sets by 4 and groups by 5 with muted descriptions") {
            val light = Theme.light()
            val style = FieldStyles.Default.resolve(light)

            style.gap shouldBe light.spacing(steps = 2f)
            style.setGap shouldBe light.spacing(steps = 4f)
            style.groupGap shouldBe light.spacing(steps = 5f)
            style.controlNudge shouldBe light.spacing(steps = 0.25f)
            style.responsiveBreakpoint shouldBe light.spacing(steps = 112f)
            style.legendStyle.fontSize shouldBe light.typography.scale.base.fontSize
            style.legendLabelStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.descriptionColor shouldBe light.colors.content.subtle
            style.invalidColor shouldBe light.colors.status.critical.content
        }
    }

    context("field") {
        test("stacks label, control, description and errors") {
            runComposeUiTest {
                setContent {
                    Themed {
                        FieldSet {
                            FieldLegend(text = "Profile")
                            FieldLegend(text = "Details", variant = FieldLegendVariant.Label)
                            FieldGroup {
                                Field(isInvalid = true, isDisabled = true) {
                                    FieldLabel(text = NAME)
                                    Input(value = "", onValueChange = {})
                                    FieldDescription(text = "Shown on your profile.")
                                    FieldError(messages = listOf("Required.", "Required.", "Too short."))
                                }
                                FieldSeparator { Text("or") }
                                FieldSeparator()
                                Field {
                                    FieldError(messages = listOf("Taken."), modifier = Modifier.testTag(TAG))
                                    FieldError(messages = emptyList())
                                }
                            }
                        }
                    }
                }

                onNodeWithText(NAME).assertExists()
                onNodeWithText("Too short.").assertExists()
                onNodeWithText("or").assertExists()
                onNodeWithTag(
                    TAG,
                ).assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive))
            }
        }

        test("hands its problem to the look of the control, but not into a popup") {
            runComposeUiTest {
                var isInvalid by mutableStateOf(false)
                setContent {
                    Themed(theme = reducedMotion) {
                        Column {
                            Field(isInvalid = isInvalid) {
                                Input(value = "", onValueChange = {}, modifier = Modifier.testTag(TAG))
                                Dialog(open = true, onOpenChange = {}) {
                                    Input(value = "", onValueChange = {}, modifier = Modifier.testTag(INNER))
                                }
                            }
                            Input(value = "", onValueChange = {}, modifier = Modifier.testTag(MARKED), isInvalid = true)
                        }
                    }
                }

                fun edgeOf(tag: String): Color {
                    val pixels = pixelsOf(tag)
                    return pixels[pixels.width / 2, 0]
                }
                val plain = edgeOf(TAG)
                val inner = edgeOf(INNER)
                edgeOf(MARKED) shouldNotBe plain
                isInvalid = true
                waitForIdle()
                edgeOf(TAG) shouldBe edgeOf(MARKED)
                edgeOf(INNER) shouldBe inner
            }
        }

        test("shares a row by weight and keeps a width of its own") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Row(modifier = Modifier.width(400.dp)) {
                            Field(modifier = Modifier.width(100.dp).testTag(TAG)) { FieldLabel(text = NAME) }
                            Field(modifier = Modifier.weight(1f).testTag(INNER)) { FieldLabel(text = NAME) }
                            Field(modifier = Modifier.weight(1f).testTag(MARKED)) { FieldLabel(text = NAME) }
                        }
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(100.dp)
                onNodeWithTag(INNER).assertWidthIsEqualTo(150.dp)
                onNodeWithTag(MARKED).assertWidthIsEqualTo(150.dp)
            }
        }

        test("marks what it fades as disabled") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            Field(isDisabled = true) { FieldLabel(text = NAME) }
                            Label(text = "Label", isDisabled = true)
                            LabelledControl(label = "Control", isDisabled = true) {
                                Checkbox(checked = true, onCheckedChange = {}, enabled = false)
                            }
                            InputGroup(enabled = false) {
                                addon { InputGroupText { Text("Unit") } }
                                input(value = "", onValueChange = {}, placeholder = "")
                            }
                        }
                    }
                }

                val isDisabled = SemanticsMatcher.keyIsDefined(SemanticsProperties.Disabled)
                listOf(NAME, "Label", "Control").forEach { text -> onNodeWithText(text).assert(isDisabled) }
                onNodeWithText("Unit").assert(hasAnyAncestor(isDisabled))
            }
        }

        test("lets the label of a separator grow with the text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                            FieldSeparator(modifier = Modifier.testTag(TAG)) { Text("or") }
                        }
                    }
                }

                val text = onNodeWithText("or").getUnclippedBoundsInRoot()
                text.height shouldBeGreaterThan 24.dp
                val space = onNodeWithTag(TAG).fetchSemanticsNode().layoutInfo.height
                space shouldBeGreaterThan SINGLE
            }
        }

        test("puts a control beside its content and aligns them to the top") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field(modifier = Modifier.width(300.dp), orientation = FieldOrientation.Horizontal) {
                            Checkbox(checked = true, onCheckedChange = {}, modifier = Modifier.testTag(TERMS))
                            FieldContent {
                                FieldTitle(text = "Accept the terms")
                                FieldDescription(text = "You agree to the rules.")
                            }
                        }
                    }
                }

                val box = onNodeWithTag(TERMS).getUnclippedBoundsInRoot()
                val title = onNodeWithText("Accept the terms").getUnclippedBoundsInRoot()
                title.left shouldBeGreaterThan box.right
                box.top shouldBe 1.dp
            }
        }

        test("centers a label beside its control") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field(modifier = Modifier.width(300.dp), orientation = FieldOrientation.Horizontal) {
                            Checkbox(checked = false, onCheckedChange = {}, modifier = Modifier.testTag(TERMS))
                            FieldLabel(text = NAME)
                        }
                    }
                }

                onNodeWithText(NAME).getUnclippedBoundsInRoot().left shouldBe 24.dp
            }
        }

        test("switches to a row when it is wide enough") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            Field(modifier = Modifier.width(500.dp), orientation = FieldOrientation.Responsive) {
                                FieldLabel(text = NAME, modifier = Modifier.testTag(TAG))
                                Text("wide")
                            }
                            Field(modifier = Modifier.width(200.dp), orientation = FieldOrientation.Responsive) {
                                FieldLabel(text = "Narrow")
                                Text("narrow")
                            }
                        }
                    }
                }

                val label = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val wide = onNodeWithText("wide").getUnclippedBoundsInRoot()
                wide.left shouldBeGreaterThan label.right
                onNodeWithText("narrow").getUnclippedBoundsInRoot().top shouldBeGreaterThan
                    onNodeWithText("Narrow").getUnclippedBoundsInRoot().top
            }
        }
    }
})
