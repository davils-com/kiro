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

package com.davils.kiro.ui.components.breadcrumb

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.direction.Direction
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "Home"

private const val MORE: String = "More"
private const val PAGE: String = "Breadcrumb"
private const val DOCUMENTATION: String = "Documentation"
private const val THEMES: String = "Themes"

@OptIn(ExperimentalTestApi::class)
class BreadcrumbTest : FunSpec({
    context("styles") {
        test("are small subtle items a step and a half apart with separators of the small icon size") {
            val light = Theme.light()
            val style = BreadcrumbStyles.Default.resolve(light)

            style.gap shouldBe light.spacing(steps = 1.5f)
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.color shouldBe light.colors.content.subtle
            style.pageColor shouldBe light.colors.content.strong
            style.separatorSize shouldBe light.sizes.sm.icon
            style.ellipsisSize shouldBe light.sizes.md.icon
        }
    }

    context("dark mode") {
        test("keeps the muted items at full strength") {
            val dark = Theme.dark()
            val style = BreadcrumbStyles.Default.resolve(dark)

            style.color shouldBe dark.colors.content.subtle
        }
    }

    context("breadcrumb") {
        test("navigates through its links") {
            val visited = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        Direction(direction = LayoutDirection.Rtl) {
                            Breadcrumb {
                                BreadcrumbItem { BreadcrumbLink(text = HOME, onClick = { record(HOME) }) }
                                BreadcrumbSeparator()
                                BreadcrumbItem { BreadcrumbEllipsis(contentDescription = MORE) }
                                BreadcrumbSeparator()
                                BreadcrumbItem { BreadcrumbPage(text = PAGE) }
                            }
                        }
                    }
                }

                onNodeWithText(HOME).performMouseInput { moveTo(center) }
                onNodeWithText(HOME).performClick()
                onNodeWithContentDescription(MORE).assertExists()
                onNodeWithText(PAGE).assertIsNotEnabled()
            }

            visited shouldBe HOME
        }

        test("opens the skipped levels from the ellipsis and goes back to one of them") {
            val visited = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Breadcrumb {
                            BreadcrumbItem { BreadcrumbLink(text = HOME, onClick = { record(HOME) }) }
                            BreadcrumbSeparator()
                            BreadcrumbItem {
                                BreadcrumbEllipsis(contentDescription = MORE) {
                                    item(label = DOCUMENTATION, onClick = { record(DOCUMENTATION) })
                                    item(label = THEMES, onClick = { record(THEMES) })
                                }
                            }
                            BreadcrumbSeparator()
                            BreadcrumbItem { BreadcrumbPage(text = PAGE) }
                        }
                    }
                }

                onNodeWithContentDescription(MORE).performMouseInput { moveTo(center) }
                onNodeWithContentDescription(MORE).performClick()
                waitForIdle()
                onNodeWithText(THEMES).performClick()
                waitForIdle()
                onNodeWithText(THEMES).assertDoesNotExist()
            }

            visited shouldBe THEMES
        }
    }

    context("handed down") {
        test("gives its style to its parts and takes a separator of the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Breadcrumb(style = breadcrumbStyle().copy(ellipsisBox = 60.dp)) {
                            BreadcrumbItem { BreadcrumbEllipsis(contentDescription = MORE) }
                            BreadcrumbSeparator { Text("/") }
                            BreadcrumbItem { BreadcrumbPage(text = PAGE) }
                        }
                    }
                }

                onNodeWithContentDescription(MORE).assertWidthIsEqualTo(60.dp)
                onNodeWithText("/").assertExists()
            }
        }
    }
})
