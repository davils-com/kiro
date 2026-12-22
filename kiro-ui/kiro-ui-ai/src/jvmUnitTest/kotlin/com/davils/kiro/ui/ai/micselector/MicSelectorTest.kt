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

package com.davils.kiro.ui.ai.micselector

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.combobox.ComboboxStyles
import com.davils.kiro.ui.components.select.SelectSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PLACEHOLDER: String = "Select a microphone"
private const val ALLOW: String = "Allow access"

private val builtIn: Microphone = Microphone(id = "built-in", name = "MacBook Pro Microphone", isDefault = true)
private val headset: Microphone = Microphone(id = "usb-1", name = "Jabra Evolve2 65")
private val devices: List<Microphone> = listOf(builtIn, headset)

@OptIn(ExperimentalTestApi::class)
class MicSelectorTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = MicSelectorStyles.Default.resolve(light)

            style.combobox shouldBe ComboboxStyles.Default.resolve(theme = light, size = SelectSize.Default)
            style.permissionGap shouldBe light.sizes.md.gap
            style.permissionPadding shouldBe light.sizes.md.padding
            style.permissionShape shouldBe light.radii.shape(light.radii.md)
            style.permissionContainer shouldBe light.colors.surface.sunken
            style.permissionBorder shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.permissionIconSize shouldBe light.sizes.md.icon
            style.allow shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Outline, ButtonSize.Sm)
        }

        test("name the field and the microphones in the language of the theme") {
            val english = MicSelectorStyles.Default.resolve(light)
            val german = MicSelectorStyles.Default.resolve(meterTheme(tag = "de"))

            english.label shouldBe "Microphone"
            english.placeholder shouldBe PLACEHOLDER
            english.noDevicesText shouldBe "No microphone found"
            english.deviceName(builtIn) shouldBe "MacBook Pro Microphone (default)"
            english.deviceName(headset) shouldBe "Jabra Evolve2 65"
            german.deviceName(builtIn) shouldBe "MacBook Pro Microphone (Standard)"
            german.allowLabel shouldBe "Zugriff erlauben"
        }
    }

    context("mic selector") {
        test("picks a microphone the caller found") {
            var selected by mutableStateOf<Microphone?>(null)
            runComposeUiTest {
                setContent {
                    Themed {
                        MicSelector(
                            devices = devices,
                            selected = selected,
                            onSelectedChange = { picked -> selected = picked },
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Role))
                onNodeWithText(PLACEHOLDER).performClick()
                waitForIdle()
                onNode(isSelectable() and hasText(headset.name)).performClick()
                waitForIdle()
                onNodeWithText(headset.name).assertExists()
            }

            selected shouldBe headset
        }

        test("says when it found no microphone") {
            runComposeUiTest {
                setContent { Themed { MicSelector(devices = emptyList(), selected = null, onSelectedChange = {}) } }

                onNodeWithText("No microphone found").assertExists()
            }
        }

        test("asks for access while the caller has none") {
            val requests = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        MicSelector(
                            devices = devices,
                            selected = null,
                            onSelectedChange = {},
                            hasPermission = false,
                            onRequestPermission = count,
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).assertDoesNotExist()
                onNodeWithText("Allow access to the microphone to choose a device.").assertExists()
                onNodeWithText(ALLOW).performClick()
            }

            requests shouldBe 1
        }

        test("shows no button for access without a way to ask") {
            runComposeUiTest {
                setContent {
                    Themed {
                        MicSelector(devices = devices, selected = null, onSelectedChange = {}, hasPermission = false)
                    }
                }

                onNodeWithText(ALLOW).assertDoesNotExist()
            }
        }
    }
})
