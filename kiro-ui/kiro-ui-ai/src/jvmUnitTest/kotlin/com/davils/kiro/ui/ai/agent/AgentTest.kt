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

package com.davils.kiro.ui.ai.agent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.components.accordion.AccordionStyles
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NAME: String = "Support assistant"
private const val MODEL: String = "claude-opus-5-5"
private const val INSTRUCTIONS: String = "Answer in the language of the customer."
private const val TOOL: String = "lookup_order"
private const val SCHEMA: String = """{ "type": "object" }"""
private const val OUTPUT: String = """{ "type": "string" }"""
private const val INSTRUCTIONS_LABEL: String = "Instructions"
private val profile: AgentProfile = AgentProfile(
    name = NAME,
    model = MODEL,
    instructions = INSTRUCTIONS,
    tools = listOf(AgentTool(name = TOOL, description = "Finds an order by its number", schema = SCHEMA)),
    outputSchema = OUTPUT,
)

@OptIn(ExperimentalTestApi::class)
class AgentTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their card, their badge and their accordion from the theme") {
            val style = AgentStyles.Default.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.padding shouldBe light.spacing(steps = 4f)
            style.sectionGap shouldBe light.spacing(steps = 3f)
            style.headerGap shouldBe light.sizes.sm.gap
            style.modelBadge shouldBe BadgeStyles.Default.resolve(light, BadgeVariant.Secondary)
            style.labelColor shouldBe light.colors.content.subtle
            style.toolNameStyle.fontFamily shouldBe light.typography.families.mono
            style.accordion.iconSize shouldBe AccordionStyles.Default.resolve(light).iconSize
        }

        test("are named in the language of the theme") {
            val german = AgentStyles.Default.resolve(reasoningTheme(tag = "de"))

            german.instructionsLabel shouldBe "Anweisungen"
            german.toolsLabel shouldBe "Werkzeuge"
            german.outputLabel shouldBe "Ausgabe"
        }
    }

    context("agent") {
        test("shows its instructions and the schema of a tool once they are opened") {
            var isOpen by mutableStateOf(false)
            var tools by mutableStateOf(emptySet<String>())
            runComposeUiTest {
                setContent {
                    Themed {
                        Agent(
                            profile = profile,
                            instructionsExpanded = isOpen,
                            onInstructionsExpandedChange = { open -> isOpen = open },
                            expandedTools = tools,
                            onExpandedToolsChange = { names -> tools = names },
                        )
                    }
                }

                onNodeWithText(MODEL, useUnmergedTree = true).assertExists()
                onNodeWithText(OUTPUT, useUnmergedTree = true).assertExists()
                onNodeWithText(INSTRUCTIONS).assertDoesNotExist()
                onNodeWithText(INSTRUCTIONS_LABEL, useUnmergedTree = true).performClick()
                waitForIdle()
                onNodeWithText(INSTRUCTIONS).assertExists()
                onNodeWithText(SCHEMA, useUnmergedTree = true).assertDoesNotExist()
                onNodeWithText(TOOL, useUnmergedTree = true).performClick()
                waitForIdle()
                onNodeWithText(SCHEMA, useUnmergedTree = true).assertExists()
            }

            isOpen shouldBe true
            tools shouldBe setOf(TOOL)
        }

        test("leaves out the parts without a value") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Agent(
                            profile = AgentProfile(name = NAME, tools = listOf(AgentTool(name = TOOL))),
                            instructionsExpanded = false,
                            onInstructionsExpandedChange = {},
                            expandedTools = setOf(TOOL),
                            onExpandedToolsChange = {},
                            style = agentStyle().copy(toolsLabel = "Abilities"),
                        )
                    }
                }

                onNodeWithText(NAME, useUnmergedTree = true).assertExists()
                onNodeWithText("Abilities").assertExists()
                onNodeWithText(INSTRUCTIONS_LABEL, useUnmergedTree = true).assertDoesNotExist()
                onNodeWithText("Output").assertDoesNotExist()
            }
        }
    }
})
