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

package com.davils.kiro.ui.ai.task

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Searched the repository"
private const val READ: String = "Read the build files"
private const val FILE: String = "build.gradle.kts"
private val items: List<TaskItem> = listOf(
    TaskItem(text = READ, files = listOf(FILE, "settings.gradle.kts")),
    TaskItem(text = "Found two modules"),
)

@OptIn(ExperimentalTestApi::class)
class TaskTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures from the controls, the spacing and the borders of the theme") {
            val style = TaskStyles.Default.resolve(light)

            style.iconSize shouldBe light.sizes.sm.icon
            style.itemGap shouldBe light.spacing(steps = 2f)
            style.fileGap shouldBe light.spacing(steps = 1.5f)
            style.line.width shouldBe light.borders.thin
            style.line.color shouldBe light.colors.stroke.default
            style.itemColor shouldBe light.colors.content.subtle
            style.fileBadge shouldBe BadgeStyles.Default.resolve(light, BadgeVariant.Outline)
        }
    }

    context("task") {
        test("shows its items and their files once the header opened them") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Task(
                            title = TITLE,
                            items = items,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                        )
                    }
                }

                onNodeWithText(READ).assertDoesNotExist()
                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNodeWithText(READ).assertExists()
                onNodeWithText(FILE).assertExists()
            }

            isExpanded shouldBe true
        }

        test("takes another icon and shows a changed indent") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Task(
                            title = TITLE,
                            items = items,
                            expanded = true,
                            onExpandedChange = {},
                            style = taskStyle().copy(indent = 30.dp, linePadding = 10.dp),
                            icon = { Text("Icon", modifier = Modifier.testTag(TAG)) },
                        )
                    }
                }

                onNodeWithTag(TAG, useUnmergedTree = true).assertExists()
                onNodeWithText(READ).getBoundsInRoot().left shouldBe 40.dp
            }
        }
    }
})
