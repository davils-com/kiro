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

package com.davils.kiro.ui.code.schema

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val INTEGER: String = "integer"
private const val PATH: String = "/orders/{id}"
private const val ITEMS: String = "items"
private const val SKU: String = "sku"
private const val REQUIRED: String = "Required"
private const val PARAMETERS: String = "Parameters"
private const val REQUEST: String = "Request body"

private val endpoint: SchemaEndpoint = SchemaEndpoint(
    method = SchemaMethod.Patch,
    path = PATH,
    description = "Changes the items of an order.",
    parameters = listOf(
        SchemaParameter(name = "id", type = "string", location = SchemaParameterLocation.Path, isRequired = true),
        SchemaParameter(name = "dryRun", type = "boolean", description = "Checks without saving."),
    ),
    requestBody = listOf(
        SchemaProperty(
            name = ITEMS,
            type = "array<Item>",
            isRequired = true,
            properties = listOf(SchemaProperty(name = SKU, type = "string", description = "The stock number.")),
        ),
    ),
    responseBody = listOf(SchemaProperty(name = "total", type = INTEGER)),
)

@OptIn(ExperimentalTestApi::class)
class SchemaDisplayTest : FunSpec({
    val light = Theme.light()
    val styles = SchemaDisplayStyles.Default

    context("styles") {
        test("derive the card, the tones and the type from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe light.spacing(steps = 4f)
            style.getTone shouldBe light.colors.status.info
            style.deleteTone shouldBe light.colors.status.critical
            style.pathStyle.fontFamily shouldBe light.typography.families.mono
            style.pathParameterColor shouldBe light.colors.accent.content
            style.requiredColor shouldBe light.colors.status.critical.content
            style.separator shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.leafIndent shouldBe light.spacing(steps = 1.5f) + light.sizes.sm.icon + light.sizes.sm.gap
            style.nestIndent shouldBe light.spacing(steps = 4f)
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.parametersLabel shouldBe PARAMETERS
            english.requestLabel shouldBe REQUEST
            english.locationLabel(SchemaParameterLocation.Header) shouldBe "Header"
            english.locationLabel(SchemaParameterLocation.Cookie) shouldBe "Cookie"
            german.locationLabel(SchemaParameterLocation.Path) shouldBe "Pfad"
            german.locationLabel(SchemaParameterLocation.Query) shouldBe "Abfrage"
            german.responseLabel shouldBe "Antwortkörper"
        }
    }

    context("schema display") {
        test("shows the method, the path, the parameters and the bodies") {
            runComposeUiTest {
                setContent { Themed { SchemaDisplay(endpoint = endpoint) } }

                onNodeWithText("PATCH").assertExists()
                onNodeWithText(PATH).assertExists()
                onNodeWithText("Changes the items of an order.").assertExists()
                onNodeWithText(PARAMETERS).assertExists()
                onNodeWithText("Path").assertExists()
                onNodeWithText("Query").assertExists()
                onNodeWithText("Checks without saving.").assertExists()
                onNodeWithText(REQUEST).assertExists()
                onNodeWithText("Response body").assertExists()
                onNodeWithText("total").assertExists()
                onAllNodesWithText(REQUIRED, useUnmergedTree = true).fetchSemanticsNodes().size shouldBe 2
            }
        }

        test("shows the properties of a property when its row is pressed") {
            val keys = DisclosureKeys()

            runComposeUiTest {
                setContent { Themed { SchemaDisplay(endpoint = endpoint, keys = keys) } }

                onNodeWithText(SKU).assertDoesNotExist()
                onNodeWithText("array<Item>", substring = true).performClick()
                waitForIdle()
                onNodeWithText(SKU).assertExists()
                onNodeWithText("The stock number.").assertExists()
            }

            keys.expanded shouldBe setOf("request/items")
        }

        test("gives every method a badge") {
            runComposeUiTest {
                setContent {
                    Themed {
                        SchemaMethod.entries.forEach { method -> SchemaDisplay(endpoint = SchemaEndpoint(method, "/")) }
                    }
                }

                SchemaMethod.entries.forEach { method -> onNodeWithText(method.name.uppercase()).assertExists() }
            }
        }

        test("keeps the type and the mark of a long name") {
            val name = "a_property_with_a_name_that_is_much_longer_than_the_card"
            val body = listOf(SchemaProperty(name = name, type = INTEGER, isRequired = true))
            runComposeUiTest {
                setContent {
                    Themed {
                        SchemaDisplay(
                            endpoint = SchemaEndpoint(method = SchemaMethod.Get, path = "/", responseBody = body),
                            modifier = Modifier.width(240.dp),
                        )
                    }
                }

                val type = onNodeWithText(INTEGER, useUnmergedTree = true)
                type.getUnclippedBoundsInRoot().width shouldBeGreaterThan 20.dp
            }
        }

        test("leaves out what it is not given") {
            runComposeUiTest {
                setContent { Themed { SchemaDisplay(endpoint = SchemaEndpoint(SchemaMethod.Get, "/health")) } }

                onNodeWithText("GET").assertExists()
                onNodeWithText(PARAMETERS).assertDoesNotExist()
                onNodeWithText(REQUEST).assertDoesNotExist()
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = schemaDisplayStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            requestLabel = "Payload",
                        )
                        SchemaDisplay(endpoint = endpoint, modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                cornerOf(TAG) shouldBe Color.Red
                onNodeWithText("Payload").assertExists()
            }
        }
    }
})
