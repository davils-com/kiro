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
@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.components.docking

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.docking.fixture.Counter
import com.davils.kiro.ui.components.docking.fixture.DockHost
import com.davils.kiro.ui.components.docking.fixture.EMPTY
import com.davils.kiro.ui.components.docking.fixture.body
import com.davils.kiro.ui.components.docking.fixture.boundsOf
import com.davils.kiro.ui.components.docking.fixture.count
import com.davils.kiro.ui.components.docking.fixture.counts
import com.davils.kiro.ui.components.docking.fixture.icon
import com.davils.kiro.ui.components.docking.fixture.tab
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.fixture.FREE
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val ALPHA: String = "Alpha"
private const val BETA: String = "Beta"
private const val GAMMA: String = "Gamma"
private const val TOOL: String = "Tool"
private const val LOG: String = "Log"
private const val MORE: String = "More"
private const val MANY: Int = 20
private const val INSET: Float = 4f

private val tabs: DockLayout = DockLayout.EMPTY.open(ALPHA).open(BETA)
private val tools: DockLayout = tabs
    .settle(view = TOOL, edge = DockEdge.Bottom)
    .settle(view = LOG, edge = DockEdge.Bottom)

private val inMenu: SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

private val checkable: SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)

private fun ComposeUiTest.openIcons() {
    onNodeWithContentDescription("Choose icons").performClick()
    waitForIdle()
}

private fun ComposeUiTest.show(host: DockHost) {
    setContent { Themed(reducedMotion) { host.Main() } }
    waitForIdle()
}

private fun showing(initial: DockLayout, steps: ComposeUiTest.(DockHost) -> Unit): DockHost {
    val host = DockHost(initial)
    runComposeUiTest {
        show(host)
        steps(host)
        waitForIdle()
    }
    return host
}

private fun ComposeUiTest.press(name: String, key: Key) {
    tab(name).requestFocus()
    tab(name).performKeyInput { pressKey(key) }
    waitForIdle()
}

private fun ComposeUiTest.isNext(name: String) {
    onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
    waitForIdle()
    body(name).assertIsFocused()
}

private fun ComposeUiTest.choose(entry: String) {
    onNodeWithText(entry).performClick()
    waitForIdle()
}

private fun ComposeUiTest.openMenu(name: String) {
    tab(name).performMouseInput { click(button = MouseButton.Secondary) }
    waitForIdle()
}

class DockAreaTest : FunSpec({
    context("tabs") {
        test("show the view of the chosen one and what stands in for none") {
            showing(tabs) { host ->
                tab(BETA).assertIsSelected()
                body(BETA).assertExists()
                body(ALPHA).assertDoesNotExist()
                tab(ALPHA).performClick()
                tab(ALPHA).assertIsSelected()
                tab(BETA).assertIsNotSelected()
                body(ALPHA).assertExists()
                host.layout = DockLayout.EMPTY
                onNodeWithText(EMPTY).assertExists()
            }
        }

        test("follow the arrow keys and close with Delete") {
            val host = showing(tabs.open(GAMMA)) { host ->
                press(name = GAMMA, key = Key.DirectionLeft)
                tab(BETA).assertIsSelected()
                tab(BETA).assertIsFocused()
                press(name = BETA, key = Key.Delete)
                host.layout.views shouldBe listOf(ALPHA, GAMMA)
                onNode(isFocused()).assertExists()
            }

            host.asked shouldContainExactly listOf(BETA)
        }

        test("close with the middle button and with the action of a screen reader") {
            val host = showing(tabs) {
                tab(ALPHA).performMouseInput { click(button = MouseButton.Tertiary) }
                waitForIdle()
                val actions = tab(BETA).fetchSemanticsNode().config[SemanticsActions.CustomActions]
                actions.map { action -> action.label } shouldBe listOf("Close $BETA")
                val isClosed = runOnIdle { actions.single().action() }
                isClosed shouldBe true
            }

            host.asked shouldContainExactly listOf(ALPHA, BETA)
        }

        test("close with their button, unless they cannot be closed") {
            val host = DockHost(tabs)
            host.item = { view -> DockItem(title = view, isClosable = view == ALPHA) { Counter(view) } }
            runComposeUiTest {
                show(host)
                listOf(ALPHA, BETA).forEach { name ->
                    val bounds = boundsOf(tab(name))
                    tab(name).performMouseInput { click(Offset(x = bounds.width - 20f, y = bounds.height / 2)) }
                    waitForIdle()
                }
                press(name = BETA, key = Key.Delete)
            }

            host.layout.views shouldBe listOf(BETA)
        }

        test("are listed in a menu when they do not fit") {
            val views = (1..MANY).map { index -> "View $index" }
            val host = showing(views.fold(DockLayout.EMPTY) { layout, view -> layout.open(view) }) {
                onNodeWithContentDescription("All tabs").performClick()
                waitForIdle()
                onNode(hasText("View 3") and inMenu).performClick()
            }

            val group = host.layout.groups.single()
            group.active shouldBe "View 3"
        }

        test("open a menu that splits, moves, closes and pops out") {
            showing(tabs) {
                openMenu(ALPHA)
                choose("Split right")
            }.layout.groups.map { group -> group.views } shouldBe listOf(listOf(BETA), listOf(ALPHA))
            showing(tabs) {
                openMenu(ALPHA)
                choose("Move to the lower edge")
            }.layout.panels.map { panel -> panel.edge } shouldBe listOf(DockEdge.Bottom)
            showing(tabs) {
                openMenu(ALPHA)
                choose("Close others")
            }.layout.views shouldBe listOf(ALPHA)
            showing(tabs) {
                openMenu(ALPHA)
                choose("Open in its own window")
            }.layout.windows.size shouldBe 1
        }
    }

    context("a window of its own") {
        test("shows its view without tabs") {
            showing(tabs.move(view = BETA, target = DockTarget.Window())) { host ->
                body(BETA).assertExists()
                tab(BETA).assertDoesNotExist()
                tab(ALPHA).assertExists()
                host.layout = host.layout.ruled(FREE)
                waitForIdle()
                tab(BETA).assertExists()
            }
        }

        test("shows the buttons of its view, also those of a tool window, and works with them") {
            val host = DockHost(tools.move(view = TOOL, target = DockTarget.Window()))
            val pressed = mutableListOf<String>()
            host.item = { view ->
                val actions: @Composable RowScope.() -> Unit = { Button(onClick = { pressed += view }) { Text(MORE) } }
                DockItem(title = view, actions = actions.takeIf { view == TOOL }) { Counter(view) }
            }
            runComposeUiTest {
                show(host)
                body(TOOL).assertExists()
                onNodeWithText(MORE).performClick()
                waitForIdle()
            }

            pressed shouldBe listOf(TOOL)
        }
    }

    context("stripes") {
        test("offer a tool window every place but the tabs") {
            val steps: ComposeUiTest.(DockHost) -> Unit = { host ->
                val isOffered = host.layout.rules.isToolTabbed
                icon(TOOL).performMouseInput { click(button = MouseButton.Secondary) }
                waitForIdle()
                onNodeWithText("Open in its own window").assertExists()
                onAllNodesWithText("Move to the tabs").assertCountEquals(listOf(isOffered).count { found -> found })
            }
            val _ = showing(initial = tools, steps = steps)
            val _ = showing(initial = tools.ruled(FREE), steps = steps)
        }

        test("run from the start to the end at the bottom and downwards at the side") {
            showing(tools.settle(view = GAMMA, edge = DockEdge.End).settle(view = MORE, edge = DockEdge.End)) {
                val first = boundsOf(icon(TOOL))
                val second = boundsOf(icon(LOG))
                second.left shouldBeGreaterThan first.left
                second.top shouldBe first.top
                first.left shouldBe INSET
                boundsOf(icon(MORE)).top shouldBeGreaterThan boundsOf(icon(GAMMA)).top
            }
        }

        test("open one tool window at a time and move the focus into it and back") {
            showing(tools) { host ->
                icon(TOOL).performClick()
                waitForIdle()
                icon(TOOL).assertIsOn()
                isNext(TOOL)
                icon(LOG).performClick()
                waitForIdle()
                icon(TOOL).assertIsOff()
                body(TOOL).assertDoesNotExist()
                isNext(LOG)
                onNodeWithContentDescription("Hide").performClick()
                waitForIdle()
                body(LOG).assertDoesNotExist()
                isNext(BETA)
                host.layout.panels.none { panel -> panel.isOpen } shouldBe true
            }
        }

        test("take single icons away and bring them back, and stay for that without any") {
            val host = showing(tools.toggle(TOOL)) { host ->
                icon(TOOL).performMouseInput { click(button = MouseButton.Secondary) }
                waitForIdle()
                choose("Hide icon")
                icon(TOOL).assertDoesNotExist()
                body(TOOL).assertDoesNotExist()
                openIcons()
                onNode(hasText(TOOL) and checkable).assertIsOff()
                onNode(hasText(LOG) and checkable).assertIsOn()
                listOf(LOG, TOOL, TOOL).forEach { name ->
                    onNode(hasText(name) and checkable).performClick()
                    waitForIdle()
                }
                onNode(hasText(TOOL) and checkable).assertIsOff()
                host.layout.panels.none { panel -> panel.isIconShown } shouldBe true
                onNode(hasText(TOOL) and checkable).performClick()
            }

            host.layout.panels.map { panel -> panel.view to panel.isIconShown } shouldBe
                listOf(TOOL to true, LOG to false)
        }

        test("offer a tool window only the edges it may lie at") {
            val limited = tools.settle(view = TOOL, edge = DockEdge.Bottom, edges = setOf(DockEdge.Bottom))
            listOf(TOOL to 0, LOG to 1).forEach { [name, count] ->
                val _ = showing(limited) {
                    icon(name).performMouseInput { click(button = MouseButton.Secondary) }
                    waitForIdle()
                    onAllNodesWithText("Move to the right edge").assertCountEquals(count)
                }
            }
        }

        test("follow the arrow keys without opening anything") {
            showing(tools) { host ->
                icon(TOOL).requestFocus()
                icon(TOOL).performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                icon(LOG).assertIsFocused()
                host.layout shouldBe tools
            }
        }
    }

    context("a view") {
        test("keeps everything it remembers while it moves within its window") {
            showing(tabs) { host ->
                count(BETA)
                host.layout = host.layout.move(view = BETA, target = DockTarget.Stripe(DockEdge.End))
                waitForIdle()
                counts(name = BETA, saved = 1, held = 1)
            }
        }

        test("keeps what it saves behind another tab and in another window") {
            showing(tabs) { host ->
                count(BETA)
                tab(ALPHA).performClick()
                waitForIdle()
                tab(BETA).performClick()
                waitForIdle()
                counts(name = BETA, saved = 1, held = 0)
                host.layout = host.layout.move(view = BETA, target = DockTarget.Window())
                waitForIdle()
                counts(name = BETA, saved = 1, held = 0)
                count(BETA)
                val window = host.layout.windows.single()
                host.layout = host.layout.attach(window.id)
                waitForIdle()
                counts(name = BETA, saved = 2, held = 0)
            }
        }

        test("stays in a window that is gone until its host closes it") {
            showing(tabs.move(view = BETA, target = DockTarget.Window())) { host ->
                count(BETA)
                val window = host.layout.windows.single()
                host.lingering = setOf(window.id)
                host.layout = host.layout.attach(window.id)
                waitForIdle()
                counts(name = BETA, saved = 1, held = 1)
                host.lingering = emptySet()
                waitForIdle()
                counts(name = BETA, saved = 1, held = 0)
            }
        }

        test("starts anew once it was closed or forgotten") {
            showing(tabs) { host ->
                count(BETA)
                host.layout = host.layout.close(BETA)
                waitForIdle()
                host.layout = host.layout.open(BETA)
                waitForIdle()
                counts(name = BETA, saved = 0, held = 0)
                count(BETA)
                host.state?.forget(BETA)
                tab(ALPHA).performClick()
                waitForIdle()
                tab(BETA).performClick()
                waitForIdle()
                counts(name = BETA, saved = 0, held = 0)
            }
        }
    }

    context("an area") {
        test("makes the group that is used the current one") {
            showing(tabs.open(view = GAMMA, isBeside = true)) { host ->
                val before = host.layout.current
                body(BETA).performClick()
                waitForIdle()
                host.layout.current shouldBe host.layout.groupOf(BETA)?.id
                (host.layout.current == before) shouldBe false
            }
        }

        test("leaves nothing to say about its names and sizes") {
            showing(tools.toggle(TOOL).open(view = GAMMA, isBeside = true)) { host ->
                findings().shouldBeEmpty()
                host.state?.dragged.shouldBeNull()
            }
        }
    }
})
