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

package com.davils.kiro.ui.code.packageinfo

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NAME: String = "kotlinx-coroutines-core"
private const val CURRENT: String = "1.9.0"
private const val NEXT: String = "1.10.2"
private const val DEPENDENCY: String = "atomicfu"
private const val HEADING: String = "Dependencies"

@OptIn(ExperimentalTestApi::class)
class PackageInfoTest : FunSpec({
    val light = Theme.light()
    val styles = PackageInfoStyles.Default

    context("styles") {
        test("derive the card, the type and the tones from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe light.spacing(steps = 4f)
            style.nameStyle.fontFamily shouldBe light.typography.families.mono
            style.majorTone shouldBe light.colors.status.warning
            style.addedTone shouldBe light.colors.status.success
            style.removedTone shouldBe light.colors.status.critical
            style.patchTone.content shouldBe light.colors.content.default
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.dependenciesLabel shouldBe HEADING
            english.versionChange(CURRENT, NEXT) shouldBe "Version 1.9.0 to 1.10.2"
            german.addedLabel shouldBe "Hinzugefügt"
            german.versionChange(CURRENT, NEXT) shouldBe "Version 1.9.0 auf 1.10.2"
        }
    }

    context("package info") {
        test("shows the name, the description, the dependencies and the badge of every change") {
            val labels = mapOf(
                PackageChange.Major to "Major",
                PackageChange.Minor to "Minor",
                PackageChange.Patch to "Patch",
                PackageChange.Added to "Added",
                PackageChange.Removed to "Removed",
            )
            labels.forEach { (change, label) ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            PackageInfo(
                                name = NAME,
                                currentVersion = CURRENT,
                                change = change,
                                description = "Coroutines for Kotlin",
                                dependencies = listOf(PackageDependency(name = DEPENDENCY, version = "0.27.0")),
                            )
                        }
                    }

                    onNodeWithText(NAME).assertExists()
                    onNodeWithText(CURRENT).assertExists()
                    onNodeWithText("Coroutines for Kotlin").assertExists()
                    onNodeWithText(HEADING).assertExists()
                    onNodeWithText(DEPENDENCY).assertExists()
                    onNodeWithText("0.27.0").assertExists()
                    onNodeWithText(label).assertExists()
                }
            }
        }

        test("speaks a change from one version to another as one text") {
            runComposeUiTest {
                setContent { Themed { PackageInfo(name = NAME, currentVersion = CURRENT, newVersion = NEXT) } }

                onNodeWithContentDescription("Version 1.9.0 to 1.10.2").assertExists()
                onNodeWithText(NEXT).assertDoesNotExist()
            }
        }

        test("leaves out what it is not given") {
            runComposeUiTest {
                setContent {
                    Themed { PackageInfo(name = NAME, dependencies = listOf(PackageDependency(name = DEPENDENCY))) }
                }

                onNodeWithText(DEPENDENCY).assertExists()
                onNodeWithText("Major").assertDoesNotExist()
                onNodeWithText(CURRENT).assertDoesNotExist()
            }
            runComposeUiTest {
                setContent { Themed { PackageInfo(name = NAME, newVersion = NEXT) } }

                onNodeWithText(NEXT).assertExists()
                onNodeWithText(HEADING).assertDoesNotExist()
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = packageInfoStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            dependenciesLabel = "Requires",
                        )
                        PackageInfo(
                            name = NAME,
                            modifier = Modifier.testTag(TAG),
                            dependencies = listOf(PackageDependency(name = DEPENDENCY)),
                            style = changed,
                        )
                    }
                }

                cornerOf(TAG) shouldBe Color.Red
                onNodeWithText("Requires").assertExists()
            }
        }
    }
})
