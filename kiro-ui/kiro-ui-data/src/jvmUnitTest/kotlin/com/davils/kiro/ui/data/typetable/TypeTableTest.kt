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

package com.davils.kiro.ui.data.typetable

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.fixture.TAG
import com.davils.kiro.ui.data.fixture.Themed
import com.davils.kiro.ui.data.fixture.Unknown
import com.davils.kiro.ui.data.fixture.formatsOf
import com.davils.kiro.ui.data.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val VARIANT: String = "variant"
private const val ON_CLICK: String = "onClick"
private const val VARIANT_TYPE: String = "ButtonVariant"
private const val INDICATOR: String = "indicator"
private const val DETAILS: String = "details"
private const val DESCRIPTION: String = "The look of the button."
private const val HEAD_ROW: Int = 10
private const val HEAD_COLUMN: Int = 100

private val entries: List<TypeEntry> = listOf(
    TypeEntry(
        name = VARIANT,
        type = VARIANT_TYPE,
        description = DESCRIPTION,
        defaultValue = "ButtonVariant.Solid",
    ),
    TypeEntry(
        name = ON_CLICK,
        type = "() -> Unit",
        description = "Called when the button is pressed.",
        isRequired = true,
        parameters = listOf(TypeParameter(name = "event", description = "The press that happened.")),
        returns = "Unit",
    ),
)

@OptIn(ExperimentalTestApi::class)
class TypeTableTest : FunSpec({
    val light = Theme.light()
    val styles = TypeTableStyles.Default

    context("styles") {
        test("derive the rows, the texts, the lines and the colors from the tokens") {
            val style = styles.resolve(light, TypeTableSize.Default)

            style.rowHeight shouldBe light.sizes.lg.height
            style.rowPadding shouldBe light.spacing(steps = 4f)
            style.columnGap shouldBe light.spacing(steps = 4f)
            style.detailsPadding shouldBe light.spacing(steps = 4f)
            style.detailsGap shouldBe light.spacing(steps = 3f)
            style.labelWidth shouldBe light.spacing(steps = 24f)
            style.indicatorSize shouldBe light.sizes.lg.icon
            style.indicatorIcon shouldBe Lucide.ChevronDown
            style.shape shouldBe light.radii.shape(light.radii.lg)
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.headContainer shouldBe light.colors.fill.soft
            style.hoverColor shouldBe light.colors.fill.hover
            style.nameStyle.fontFamily shouldBe light.typography.families.mono
            style.nameStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.typeColor shouldBe light.colors.content.subtle
            style.requiredColor shouldBe light.colors.status.critical.content
        }

        test("set the rows of the compact size lower, with smaller text") {
            val style = styles.resolve(light, TypeTableSize.Compact)

            style.rowHeight shouldBe light.sizes.sm.height
            style.rowPadding shouldBe light.spacing(steps = 3f)
            style.indicatorSize shouldBe light.sizes.sm.icon
            style.typeStyle.fontSize shouldBe light.typography.scale.xs.fontSize
        }

        test("label the table in the language of the theme") {
            val english = styles.resolve(light, TypeTableSize.Default)
            val german = styles.resolve(light.copy(formats = formatsOf("de")), TypeTableSize.Default)

            english.nameHeader shouldBe "Name"
            english.defaultLabel shouldBe "Default"
            english.requiredLabel shouldBe "Required"
            german.typeHeader shouldBe "Typ"
            german.parametersLabel shouldBe "Parameter"
            german.returnsLabel shouldBe "Rückgabe"
        }

        test("open the rows without motion when the motion is reduced") {
            val still = light.copy(motion = light.motion.copy(isReduced = true))
            val style = styles.resolve(still, TypeTableSize.Default)

            style.enter shouldBe EnterTransition.None
            style.exit shouldBe ExitTransition.None
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("type table") {
        test("asks to open a row on a click and to close it on Enter") {
            val asked = runLoggingComposeUiTest<Set<String>> { log ->
                setContent {
                    Themed {
                        var open by remember { mutableStateOf(emptySet<String>()) }
                        TypeTable(
                            entries = entries,
                            expanded = open,
                            onExpandedChange = { names ->
                                open = names
                                log(names)
                            },
                            modifier = Modifier.width(500.dp),
                        )
                    }
                }

                onNodeWithText(VARIANT_TYPE).assertExists()
                onNodeWithText(VARIANT).performClick()
                onNodeWithText(DESCRIPTION).assertExists()
                onNodeWithText(ON_CLICK).performClick()
                val row = onNodeWithText(VARIANT)
                row.requestFocus()
                row.performKeyInput { pressKey(Key.Enter) }
                onNodeWithText(DESCRIPTION).assertDoesNotExist()
            }

            asked.map { names -> names.sorted().joinToString(separator = " ") } shouldBe listOf(
                VARIANT,
                "$ON_CLICK $VARIANT",
                ON_CLICK,
            )
        }

        test("says whether a row is open and opens and closes it through its actions") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var open by remember { mutableStateOf(setOf(ON_CLICK)) }
                        TypeTable(entries = entries, expanded = open, onExpandedChange = { names -> open = names })
                    }
                }

                val closed = onNodeWithText(VARIANT)
                closed.assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
                closed.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))
                closed.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                closed.performSemanticsAction(SemanticsActions.Expand)
                onNodeWithText(DESCRIPTION).assertExists()
                onNodeWithText(ON_CLICK).performSemanticsAction(SemanticsActions.Collapse)
                onNodeWithText("Called when the button is pressed.").assertDoesNotExist()
            }
        }

        test("shows the description, the type, the default, the parameters and the return of an open row") {
            runComposeUiTest {
                setContent {
                    Themed {
                        TypeTable(entries = entries, expanded = setOf(VARIANT, ON_CLICK), onExpandedChange = {})
                    }
                }

                onNodeWithText("ButtonVariant.Solid").assertExists()
                onNodeWithText("Default").assertExists()
                onNodeWithText("Parameters").assertExists()
                onNodeWithText("event").assertExists()
                onNodeWithText("The press that happened.").assertExists()
                onNodeWithText("Returns").assertExists()
                onNodeWithText("Unit").assertExists()
                onNodeWithContentDescription("Required", useUnmergedTree = true).assertExists()
            }
        }

        test("draws a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = typeTableStyle(TypeTableSize.Default).copy(headContainer = Color.Red)
                        TypeTable(
                            entries = entries,
                            expanded = emptySet(),
                            onExpandedChange = {},
                            modifier = Modifier.width(300.dp).testTag(TAG),
                            style = changed,
                        )
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[HEAD_COLUMN, HEAD_ROW] shouldBe Color.Red
            }
        }

        test("takes an indicator and details of the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        TypeTable(
                            entries = entries,
                            expanded = setOf(VARIANT),
                            onExpandedChange = {},
                            indicator = { isExpanded ->
                                Box(Modifier.size(10.dp).testTag(INDICATOR + isExpanded))
                            },
                            details = { entry -> Box(Modifier.size(10.dp).testTag(DETAILS + entry.name)) },
                        )
                    }
                }

                onNodeWithTag(INDICATOR + true, useUnmergedTree = true).assertExists()
                onAllNodesWithTag(INDICATOR + false, useUnmergedTree = true).assertCountEquals(1)
                onNodeWithTag(DETAILS + VARIANT).assertExists()
                onNodeWithTag(DETAILS + ON_CLICK).assertDoesNotExist()
                onNodeWithText(VARIANT).assert(hasClickAction())
            }
        }
    }
})
