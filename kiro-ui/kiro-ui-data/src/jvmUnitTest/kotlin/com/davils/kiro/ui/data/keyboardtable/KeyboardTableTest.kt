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

package com.davils.kiro.ui.data.keyboardtable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.kbd.KbdStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.fixture.TAG
import com.davils.kiro.ui.data.fixture.Themed
import com.davils.kiro.ui.data.fixture.Unknown
import com.davils.kiro.ui.data.fixture.formatsOf
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val KEY: String = "key"
private const val KEYS_HEADER: String = "Shortcut"
private const val TEXT_HEADER: String = "Action"
private const val LINE_ROW: Int = 31
private const val LINE_COLUMN: Int = 150
private const val KEYS: Int = 3
private const val SAVE: String = "Save the document"

@OptIn(ExperimentalTestApi::class)
class KeyboardTableTest : FunSpec({
    val light = Theme.light()
    val styles = KeyboardTableStyles.Default

    context("styles") {
        test("derive the texts, the key caps and the lines from the tokens") {
            val style = styles.resolve(light, KeyboardTableSize.Default)

            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.textColor shouldBe light.colors.content.default
            style.headColor shouldBe light.colors.content.subtle
            style.kbd shouldBe KbdStyles.Default.resolve(light)
            style.keyGap shouldBe light.spacing(steps = 1f)
            style.keysWidth shouldBe light.spacing(steps = 24f)
            style.columnGap shouldBe light.spacing(steps = 6f)
            style.rowPadding shouldBe light.spacing(steps = 2.5f)
            style.alignment shouldBe Alignment.CenterVertically
            style.divider shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
        }

        test("set the rows of the compact size closer, with smaller text and smaller key caps") {
            val style = styles.resolve(light, KeyboardTableSize.Compact)

            style.textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style.rowPadding shouldBe light.spacing(steps = 1.5f)
            style.columnGap shouldBe light.spacing(steps = 4f)
            style.kbd.height shouldBe light.spacing(steps = 4.5f)
            style.kbd.minWidth shouldBe light.spacing(steps = 4.5f)
        }

        test("name the columns in the language of the theme") {
            val english = styles.resolve(light, KeyboardTableSize.Default)
            val german = styles.resolve(light.copy(formats = formatsOf("de")), KeyboardTableSize.Default)

            english.keysHeader shouldBe KEYS_HEADER
            english.descriptionHeader shouldBe TEXT_HEADER
            german.keysHeader shouldBe "Tastenkürzel"
            german.descriptionHeader shouldBe "Aktion"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("keyboard table") {
        test("shows the headings and sets what the shortcuts do in one column beside their keys") {
            runComposeUiTest {
                setContent {
                    Themed {
                        KeyboardTable(modifier = Modifier.width(400.dp)) {
                            shortcut(keys = listOf("Ctrl", "S"), description = SAVE)
                            shortcut(keys = listOf("Ctrl", "Shift", "P"), description = "Open the command menu")
                        }
                    }
                }

                val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
                onNodeWithText(KEYS_HEADER).assert(heading)
                onNodeWithText(TEXT_HEADER).assert(heading)
                val save = onNodeWithText(SAVE).getUnclippedBoundsInRoot()
                val menu = onNodeWithText("Open the command menu").getUnclippedBoundsInRoot()
                save.left shouldBe menu.left
                save.left shouldBe onNodeWithText(TEXT_HEADER).getUnclippedBoundsInRoot().left
                onNodeWithText("S").assertLeftPositionInRootIsEqualTo(0.dp)
                onNodeWithText("Shift").assertLeftPositionInRootIsEqualTo(0.dp)
            }
        }

        test("leaves the headings out") {
            runComposeUiTest {
                setContent {
                    Themed {
                        KeyboardTable(modifier = Modifier.testTag(TAG), isHeaderShown = false) {
                            shortcut(keys = listOf("Esc")) { Box(Modifier.size(width = 80.dp, height = 30.dp)) }
                        }
                    }
                }

                onNodeWithText(KEYS_HEADER).assertDoesNotExist()
                onNodeWithTag(TAG).assertHeightIsEqualTo(30.dp)
            }
        }

        test("draws a changed style and a key cap of the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = keyboardTableStyle(KeyboardTableSize.Default).copy(
                            divider = Border(width = 2.dp, color = Color.Red),
                            rowPadding = 10.dp,
                            keyGap = 6.dp,
                            keysWidth = 200.dp,
                            keysFraction = 0.75f,
                            columnGap = 0.dp,
                        )
                        KeyboardTable(
                            modifier = Modifier.width(300.dp).testTag(TAG),
                            isHeaderShown = false,
                            style = changed,
                            key = { Box(Modifier.size(width = 30.dp, height = 20.dp).testTag(KEY)) },
                        ) {
                            shortcut(keys = listOf("Ctrl", "Alt", "Del")) { Box(Modifier.size(20.dp).testTag(SAVE)) }
                            shortcut(keys = emptyList()) { Box(Modifier.size(20.dp)) }
                        }
                    }
                }

                val keys = onAllNodesWithTag(testTag = KEY, useUnmergedTree = true)
                keys.assertCountEquals(KEYS)
                keys[1].assertLeftPositionInRootIsEqualTo(36.dp)
                onNodeWithTag(SAVE).assertLeftPositionInRootIsEqualTo(200.dp)
                onNodeWithTag(TAG).assertHeightIsEqualTo(62.dp)
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[LINE_COLUMN, LINE_ROW] shouldBe Color.Red
            }
        }
    }
})
