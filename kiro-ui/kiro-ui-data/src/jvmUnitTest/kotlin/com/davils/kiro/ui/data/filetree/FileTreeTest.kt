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

package com.davils.kiro.ui.data.filetree

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.TreeState
import com.davils.kiro.ui.data.fixture.TAG
import com.davils.kiro.ui.data.fixture.Themed
import com.davils.kiro.ui.data.fixture.formatsOf
import com.davils.kiro.ui.data.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.data.rememberTreeState
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.File
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe

private const val SRC: String = "src"
private const val MAIN: String = "Main.kt"
private const val APP: String = "App.kt"
private const val README: String = "README.md"
private const val VENDOR: String = "vendor"
private const val ICON: String = "icon"
private const val TEXT: Float = 4.5f
private const val GLARE: Float = 0.05f
private const val MARK: String = "mark"
private const val SELECTED_COLUMN: Int = 280
private const val CHEVRON_X: Float = 12f
private const val GUIDE_ROW: Int = 40
private const val GUIDE_COLUMN: Int = 15

private val project: List<TreeNode> = listOf(
    TreeNode(
        id = SRC,
        label = SRC,
        children = listOf(TreeNode(id = MAIN, label = MAIN), TreeNode(id = APP, label = APP)),
    ),
    TreeNode(id = VENDOR, label = VENDOR, isBranch = true),
    TreeNode(id = "secret", label = "secret.env", isDisabled = true),
    TreeNode(id = README, label = README),
)

private fun stateOf(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, text)

private fun contrastOf(front: Color, back: Color): Float {
    val lights = listOf(front, back).map { color -> color.luminance() + GLARE }
    return lights.max() / lights.min()
}

@OptIn(ExperimentalTestApi::class)
class FileTreeTest : FunSpec({
    val light = Theme.light()
    val styles = FileTreeStyles.Default

    context("styles") {
        test("derive the rows, the icons and the colors from the tokens") {
            val style = styles.resolve(light)

            style.rowHeight shouldBe light.sizes.sm.height
            style.indent shouldBe light.spacing(steps = 4f)
            style.padding shouldBe light.spacing(steps = 2f)
            style.gap shouldBe light.sizes.sm.gap
            style.shape shouldBe light.radii.shape(light.radii.sm)
            style.iconSize shouldBe light.sizes.sm.icon
            style.chevronSize shouldBe light.sizes.sm.icon
            style.chevronIcon shouldBe Lucide.ChevronRight
            style.folderIcon shouldBe Lucide.Folder
            style.openFolderIcon shouldBe Lucide.FolderOpen
            style.fileIcon shouldBe Lucide.File
            style.guide shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.colors.container.hovered shouldBe light.colors.fill.hover
            style.colors.container.pressed shouldBe light.colors.fill.pressed
            style.selectedColors.container.default shouldBe light.colors.accent.soft
            style.selectedColors.content.default shouldBe light.colors.accent.content
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.markStyle.fontFamily shouldBe light.typography.families.mono
            style.marks[FileStatus.Added]?.color shouldBe light.colors.status.success.content
            style.marks[FileStatus.Modified]?.color shouldBe light.colors.status.warning.content
            style.marks[FileStatus.Deleted]?.color shouldBe light.colors.status.critical.content
            style.marks[FileStatus.Renamed]?.color shouldBe light.colors.status.info.content
            style.marks[FileStatus.Untracked]?.color shouldBe light.colors.accent.content
        }

        test("keep the letters of the states readable on every row") {
            listOf(light, Theme.dark()).forEach { theme ->
                val style = styles.resolve(theme)
                val rows = listOf(
                    theme.colors.surface.canvas,
                    theme.colors.surface.raised,
                    theme.colors.fill.hover,
                    theme.colors.accent.soft,
                )
                val letters = style.marks.values.map { mark -> mark.color }
                val worst = letters.flatMap { letter -> rows.map { row -> contrastOf(front = letter, back = row) } }
                worst.min() shouldBeGreaterThanOrEqual TEXT
            }
        }

        test("mark the states with the letters of version control and say them in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(light.copy(formats = formatsOf("de")))

            english.marks.values.joinToString(separator = "") { mark -> mark.letter } shouldBe "AMDRU"
            english.marks[FileStatus.Modified]?.label shouldBe "Modified"
            english.expandedText shouldBe "Expanded"
            german.marks[FileStatus.Deleted]?.label shouldBe "Gelöscht"
            german.collapsedText shouldBe "Zugeklappt"
            german.loadingText shouldBe "Wird geladen…"
        }
    }

    context("file tree") {
        test("opens a folder and chooses a file on a click") {
            val state = TreeState()
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        FileTree(nodes = project, state = state, onSelect = { node -> log(node.id) })
                    }
                }

                onNodeWithText(MAIN).assertDoesNotExist()
                onNodeWithText(SRC).performClick()
                onNodeWithText(MAIN).performClick()
                onNodeWithText(MAIN).assertIsSelected()
                onNodeWithText(SRC).performClick()
                onNodeWithText(MAIN).assertDoesNotExist()
            }

            chosen shouldBe listOf(MAIN)
            state.selected shouldBe setOf(MAIN)
            state.expanded shouldBe emptySet()
        }

        test("starts from a remembered state with open folders, a chosen file and checked rows") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val state = rememberTreeState(
                            expanded = setOf(SRC),
                            selected = setOf(APP),
                            checked = setOf(MAIN),
                        )
                        FileTree(nodes = project, state = state)
                    }
                }

                onNodeWithText(MAIN).assertExists()
                onNodeWithText(APP).assertIsSelected()
            }
        }

        test("moves, opens, closes and chooses with the keys, and finds a row by its first letter") {
            val state = TreeState()
            runComposeUiTest {
                setContent {
                    Themed {
                        FileTree(nodes = project, state = state)
                    }
                }

                onNodeWithText(SRC).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                state.expanded shouldBe setOf(SRC)
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(MAIN).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { pressKey(Key.Enter) }
                state.selected shouldBe setOf(APP)
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithText(SRC).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                state.expanded shouldBe emptySet()
                onRoot().performKeyInput { pressKey(Key.MoveEnd) }
                onNodeWithText(README).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionUp) }
                onNodeWithText(VENDOR).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.MoveHome) }
                onNodeWithText(SRC).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.R) }
                onNodeWithText(README).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                state.selected shouldBe setOf(README)
                onRoot().performKeyInput { pressKey(Key.V) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                state.expanded shouldBe setOf(VENDOR)
                onRoot().performKeyInput { pressKey(Key.F2) }
                state.expanded shouldBe setOf(VENDOR)
            }
        }

        test("says the status of a file and whether a folder is open, and opens it through its actions") {
            val state = TreeState()
            runComposeUiTest {
                setContent {
                    Themed {
                        FileTree(
                            nodes = project,
                            state = state,
                            statuses = mapOf(README to FileStatus.Modified, SRC to FileStatus.Added),
                        )
                    }
                }

                onNodeWithText(README).assert(stateOf(text = "Modified"))
                onNodeWithText("M").assertExists()
                onNodeWithText(SRC).assert(stateOf(text = "Added, Collapsed"))
                onNodeWithText(SRC).performSemanticsAction(SemanticsActions.Expand)
                onNodeWithText(SRC).assert(stateOf(text = "Added, Expanded"))
                onNodeWithText(SRC).performSemanticsAction(SemanticsActions.Collapse)
                state.expanded shouldBe emptySet()
            }
        }

        test("shows an open folder without children as loading and opens a folder by its chevron") {
            val state = TreeState(expanded = setOf(VENDOR))
            runComposeUiTest {
                setContent {
                    Themed {
                        FileTree(nodes = project, state = state, modifier = Modifier.width(300.dp))
                    }
                }

                onNodeWithText("Loading…").assertExists()
                onNodeWithText(SRC).performTouchInput { click(Offset(x = CHEVRON_X, y = centerY)) }
                state.expanded shouldBe setOf(VENDOR, SRC)
                state.selected shouldBe emptySet()
            }
        }

        test("draws a changed style: the chosen file and the lines of depth") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = fileTreeStyle().copy(
                            guide = Border(width = 4.dp, color = Color.Blue),
                            selectedColors = fileTreeStyle().selectedColors.copy(
                                container = StateValue(default = Color.Red),
                            ),
                            padding = 0.dp,
                            chevronSize = 30.dp,
                        )
                        FileTree(
                            nodes = project,
                            state = TreeState(expanded = setOf(SRC), selected = setOf(MAIN)),
                            modifier = Modifier.width(300.dp).testTag(TAG),
                            style = changed,
                        )
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[GUIDE_COLUMN, GUIDE_ROW] shouldBe Color.Blue
                pixels[SELECTED_COLUMN, GUIDE_ROW] shouldBe Color.Red
            }
        }

        test("takes icons and marks of the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        FileTree(
                            nodes = project,
                            state = TreeState(),
                            statuses = mapOf(README to FileStatus.Deleted),
                            icon = { node, _ -> Box(Modifier.size(10.dp).testTag(ICON + node.id)) },
                            mark = { status -> Box(Modifier.size(10.dp).testTag(MARK + status)) },
                        )
                    }
                }

                onNodeWithTag(ICON + SRC, useUnmergedTree = true).assertExists()
                onNodeWithTag(ICON + README, useUnmergedTree = true).assertExists()
                onNodeWithTag(MARK + FileStatus.Deleted, useUnmergedTree = true).assertExists()
                onNodeWithText("D").assertDoesNotExist()
            }
        }
    }
})
