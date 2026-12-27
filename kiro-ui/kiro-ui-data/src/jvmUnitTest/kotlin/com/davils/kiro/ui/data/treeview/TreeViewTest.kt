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

package com.davils.kiro.ui.data.treeview

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.checkbox.CheckboxStyles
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
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TEAM: String = "Team"
private const val DESIGN: String = "Design"
private const val ANNA: String = "Anna"
private const val BEN: String = "Ben"
private const val CARLA: String = "Carla"
private const val GUEST: String = "Guest"
private const val ARCHIVE: String = "Archive"
private const val RENAME: String = "New name"
private const val OUTSIDE: String = "outside"
private const val ICON: String = "icon"
private const val TRAILING: String = "trailing"
private const val CHEVRON_X: Float = 14f
private const val CHECK_X: Float = 34f
private const val DEEP_CHECK_X: Float = 66f
private const val ROW: Int = 14
private const val COLUMN: Int = 280

private val people: List<TreeNode> = listOf(
    TreeNode(
        id = TEAM,
        label = TEAM,
        children = listOf(
            TreeNode(
                id = DESIGN,
                label = DESIGN,
                children = listOf(TreeNode(id = ANNA, label = ANNA), TreeNode(id = BEN, label = BEN)),
            ),
            TreeNode(id = CARLA, label = CARLA),
            TreeNode(id = GUEST, label = GUEST, isDisabled = true),
        ),
    ),
    TreeNode(id = ARCHIVE, label = ARCHIVE, isBranch = true),
)

private val cascading: TreeViewOptions = TreeViewOptions(checks = TreeCheckStrategy.Cascade)

private fun toggled(state: ToggleableState): SemanticsMatcher =
    SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, state)

@OptIn(ExperimentalTestApi::class)
class TreeViewTest : FunSpec({
    val light = Theme.light()
    val styles = TreeViewStyles.Default

    context("styles") {
        test("derive the rows, the check boxes and the field for renaming from the tokens") {
            val style = styles.resolve(light)

            style.rowHeight shouldBe light.sizes.sm.height
            style.indent shouldBe light.spacing(steps = 4f)
            style.padding shouldBe light.spacing(steps = 2f)
            style.gap shouldBe light.sizes.sm.gap
            style.chevronSize shouldBe light.sizes.sm.icon
            style.chevronIcon shouldBe Lucide.ChevronRight
            style.shape shouldBe light.radii.shape(light.radii.sm)
            style.checkbox shouldBe CheckboxStyles.Default.resolve(light)
            style.colors.container.hovered shouldBe light.colors.fill.hover
            style.selectedColors.container.default shouldBe light.colors.accent.soft
            style.guide shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.renameBorder shouldBe Border(width = light.borders.thin, color = light.colors.stroke.focus)
            style.renamePadding shouldBe light.spacing(steps = 1f)
            style.cursorColor shouldBe light.colors.accent.solid
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("name the field for renaming and the states in the language of the theme") {
            styles.resolve(light).renameLabel shouldBe RENAME
            val german = styles.resolve(light.copy(formats = formatsOf("de")))

            german.renameLabel shouldBe "Neuer Name"
            german.expandedText shouldBe "Aufgeklappt"
        }
    }

    context("selection") {
        test("chooses one node at a time with a click or Enter, and never a disabled one") {
            val state = TreeState(expanded = setOf(TEAM))
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(nodes = people, state = state)
                    }
                }

                onNodeWithText(CARLA).performClick()
                onNodeWithText(CARLA).assertIsSelected()
                onNodeWithText(GUEST).performClick()
                state.selected shouldBe setOf(CARLA)
                onNodeWithText(CARLA).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionUp) }
                onRoot().performKeyInput { pressKey(Key.Enter) }
                state.selected shouldBe setOf(DESIGN)
                onNodeWithText(CARLA).assertIsNotSelected()
            }
        }

        test("adds and takes away nodes when several can be chosen, and chooses every shown node at once") {
            val state = TreeState(expanded = setOf(TEAM))
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = state,
                            options = TreeViewOptions(selection = TreeSelectionMode.Multiple),
                        )
                    }
                }

                onNodeWithText(CARLA).performClick()
                onNodeWithText(DESIGN).performClick()
                onNodeWithText(CARLA).performClick()
                state.selected shouldBe setOf(DESIGN)
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                state.selected shouldBe setOf(DESIGN, CARLA)
                onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.A) } }
                state.selected shouldBe setOf(TEAM, DESIGN, CARLA, ARCHIVE)
            }
        }

        test("opens a branch on a click when nothing can be chosen") {
            val state = TreeState()
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = state,
                            options = TreeViewOptions(selection = TreeSelectionMode.None),
                        )
                    }
                }

                onNodeWithText(TEAM).performClick()
                onNodeWithText(CARLA).performClick()
                onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.A) } }
                state.expanded shouldBe setOf(TEAM)
                state.selected shouldBe emptySet()
                onNodeWithText(CARLA).assertIsNotSelected()
            }
        }
    }

    test("opens a branch in the state it has now, not in the one it began with") {
        val states = List(2) { TreeState() }
        var place by mutableIntStateOf(0)
        runComposeUiTest {
            setContent { Themed { TreeView(nodes = people, state = states[place]) } }
            place = 1
            waitForIdle()

            onNodeWithText(TEAM).performTouchInput { click(Offset(x = CHEVRON_X, y = centerY)) }
            waitForIdle()
            states.map { state -> state.expanded } shouldBe listOf(emptySet(), setOf(TEAM))
        }
    }

    context("a list of nodes that changes in place") {
        test("shows a node that is added to it") {
            runComposeUiTest {
                val nodes = mutableStateListOf(TreeNode(id = TEAM, label = TEAM))
                setContent { Themed { TreeView(nodes = nodes, state = TreeState()) } }

                nodes += TreeNode(id = ARCHIVE, label = ARCHIVE)
                waitForIdle()

                onNodeWithText(ARCHIVE).assertExists()
            }
        }
    }

    context("check boxes") {
        test("check a branch with everything below it and say when it is checked in part") {
            val state = TreeState(expanded = setOf(TEAM, DESIGN))
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = state,
                            options = TreeViewOptions(checks = TreeCheckStrategy.Cascade),
                        )
                    }
                }

                onNodeWithText(TEAM).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                state.checked shouldBe setOf(DESIGN, ANNA, BEN)
                onNodeWithText(ANNA).assert(toggled(state = ToggleableState.On))
                onNodeWithText(TEAM).assert(toggled(state = ToggleableState.Indeterminate))
                onNodeWithText(BEN).performTouchInput { click(Offset(x = DEEP_CHECK_X, y = centerY)) }
                state.checked shouldBe setOf(ANNA)
                onNodeWithText(DESIGN).assert(toggled(state = ToggleableState.Indeterminate))
                state.selected shouldBe emptySet()
            }
        }

        test("keep a checked branch checked when its children arrive, in several steps") {
            val state = TreeState(expanded = setOf(TEAM, DESIGN), checked = setOf(TEAM))
            runComposeUiTest {
                var nodes by mutableStateOf(listOf(TreeNode(id = TEAM, label = TEAM, isBranch = true)))
                setContent { Themed { TreeView(nodes = nodes, state = state, options = cascading) } }

                val design = TreeNode(id = DESIGN, label = DESIGN, isBranch = true)
                nodes = listOf(TreeNode(id = TEAM, label = TEAM, children = listOf(design)))
                waitForIdle()
                nodes = listOf(TreeNode(id = TEAM, label = TEAM, children = listOf(people.first().children.first())))
                waitForIdle()

                listOf(TEAM, DESIGN, ANNA, BEN).forEach { name ->
                    onNodeWithText(name).assert(toggled(state = ToggleableState.On))
                }
                state.checked shouldBe setOf(TEAM, DESIGN, ANNA, BEN)
                onNodeWithText(BEN).performTouchInput { click(Offset(x = DEEP_CHECK_X, y = centerY)) }
                state.checked shouldBe setOf(ANNA)
            }
        }

        test("check a branch once the children that were not checked are gone") {
            val state = TreeState(expanded = setOf(DESIGN), checked = setOf(ANNA))
            runComposeUiTest {
                val design = people.first().children.first()
                var nodes by mutableStateOf(listOf(design))
                setContent { Themed { TreeView(nodes = nodes, state = state, options = cascading) } }

                onNodeWithText(DESIGN).assert(toggled(state = ToggleableState.Indeterminate))
                nodes = listOf(design.copy(children = design.children.take(1)))
                waitForIdle()

                onNodeWithText(DESIGN).assert(toggled(state = ToggleableState.On))
                state.checked shouldBe setOf(DESIGN, ANNA)
            }
        }

        test("check every node on its own") {
            val state = TreeState(expanded = setOf(TEAM))
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = state,
                            options = TreeViewOptions(checks = TreeCheckStrategy.Independent),
                        )
                    }
                }

                onNodeWithText(TEAM).performTouchInput { click(Offset(x = CHECK_X, y = centerY)) }
                state.checked shouldBe setOf(TEAM)
                onNodeWithText(CARLA).assert(toggled(state = ToggleableState.Off))
            }
        }
    }

    context("renaming") {
        test("renames a node after F2 and Enter, and keeps it after Escape") {
            val renamed = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = TreeState(),
                            onRename = { node, label -> log("${node.id}=$label") },
                        )
                    }
                }

                onNodeWithText(TEAM).requestFocus()
                onRoot().performKeyInput { pressKey(Key.F2) }
                onNodeWithContentDescription(RENAME).performTextReplacement(" People ")
                onRoot().performKeyInput { pressKey(Key.Enter) }
                onNodeWithContentDescription(RENAME).assertDoesNotExist()
                onNodeWithText(TEAM).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.F2) }
                onNodeWithContentDescription(RENAME).performTextReplacement("Staff")
                onRoot().performKeyInput { pressKey(Key.Escape) }
                onNodeWithContentDescription(RENAME).assertDoesNotExist()
                onRoot().performKeyInput { pressKey(Key.F2) }
                onRoot().performKeyInput { pressKey(Key.Enter) }
                onRoot().performKeyInput { pressKey(Key.F2) }
                onNodeWithText(ARCHIVE).performClick()
            }

            renamed shouldBe listOf("$TEAM=People")
        }

        test("leaves the focus where a click put it when that ends a renaming") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            TreeView(nodes = people, state = TreeState(), onRename = { _, _ -> })
                            Box(modifier = Modifier.testTag(OUTSIDE).size(8.dp).focusable())
                        }
                    }
                }

                onNodeWithText(TEAM).requestFocus()
                onRoot().performKeyInput { pressKey(Key.F2) }
                onNodeWithContentDescription(RENAME).assertIsFocused()
                onNodeWithTag(OUTSIDE).requestFocus()
                waitForIdle()
                onNodeWithContentDescription(RENAME).assertDoesNotExist()
                onNodeWithTag(OUTSIDE).assertIsFocused()
            }
        }

        test("allows no renaming without a callback") {
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(nodes = people, state = TreeState())
                    }
                }

                onNodeWithText(TEAM).requestFocus()
                onRoot().performKeyInput { pressKey(Key.F2) }
                onNodeWithContentDescription(RENAME).assertDoesNotExist()
            }
        }
    }

    context("tree view") {
        test("shows an open branch without children as loading") {
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(nodes = people, state = TreeState(expanded = setOf(ARCHIVE)))
                    }
                }

                onNodeWithText("Loading…").assertExists()
            }
        }

        test("draws a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val base = treeViewStyle()
                        val changed = base.copy(
                            selectedColors = base.selectedColors.copy(container = StateValue(default = Color.Red)),
                        )
                        TreeView(
                            nodes = people,
                            state = TreeState(selected = setOf(TEAM)),
                            modifier = Modifier.width(300.dp).testTag(TAG),
                            style = changed,
                        )
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[COLUMN, ROW] shouldBe Color.Red
            }
        }

        test("takes what is shown before and after a label from the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        TreeView(
                            nodes = people,
                            state = TreeState(),
                            icon = { node, isExpanded ->
                                Box(Modifier.size(10.dp).testTag(ICON + node.id + isExpanded))
                            },
                            trailing = { node -> Box(Modifier.size(10.dp).testTag(TRAILING + node.id)) },
                        )
                    }
                }

                onNodeWithTag(ICON + TEAM + false, useUnmergedTree = true).assertExists()
                onNodeWithTag(TRAILING + ARCHIVE, useUnmergedTree = true).assertExists()
            }
        }
    }
})
