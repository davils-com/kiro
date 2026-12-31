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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.UnreadableFlag
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private const val SAVE: String = "app.save"

private const val WRAP: String = "app.wrap"

private const val LABEL: String = "Label"

private val Bar: MenuKey = menuKey("bar")

private val Files: Destination<FilesRoute, NoController> = screen(id = "files", sample = FilesRoute)

private val Close: ShortcutAction = shortcutAction(id = "app.close", title = "Close") {
    binding(shortcut("W", KeyModifier.Primary))
}

private fun MenuTree.action(index: Int = 0): MenuNode.Action = nodes.value[index].shouldBeInstanceOf<MenuNode.Action>()

private fun statesOf(tree: MenuTree): List<String> = tree.nodes.value.map { node -> "$node" }

class MenuStateTest : FunSpec({
    coroutineTestScope = true

    context("the state of an entry") {
        test("disables an action at its place and refuses to run it meanwhile") {
            val canSave = MutableStateFlow(false)
            val runs = MutableStateFlow(0)
            val bar = menu(Bar) {
                action(id = SAVE, label = LABEL, isEnabled = { _ -> canSave.asLiveValue() }) { _ -> runs.value += 1 }
                action(id = "app.print", label = Message.of(LABEL), isEnabled = { _ -> canSave.asLiveValue() }) { _ -> }
                action(Close, isEnabled = { _ -> canSave.asLiveValue() }) { _ -> }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                List(size = 3) { index -> tree.action(index).isEnabled } shouldBe listOf(false, false, false)
                tree.run(tree.action()) shouldBe false
                canSave.value = true
                testCoroutineScheduler.runCurrent()
                List(size = 3) { index -> tree.action(index).isEnabled } shouldBe listOf(true, true, true)
                tree.run(tree.action()) shouldBe true
                runs.value shouldBe 1
            }
        }

        test("disables an item at its place and does not open its page meanwhile") {
            val allowed = MutableStateFlow(false)
            val bar = menu(Bar) {
                val state = { _: WindowHandle -> allowed.asLiveValue() }
                item(Files, isEnabled = state)
                item(Files, label = Message.of(LABEL), isEnabled = state)
                item(FilesRoute, isEnabled = state)
                item(FilesRoute, label = Message.of(LABEL), isEnabled = state)
            }
            desk(Files) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                val items = { tree.nodes.value.map { node -> node.shouldBeInstanceOf<MenuNode.Item>() } }
                items().map { item -> item.isEnabled } shouldBe listOf(false, false, false, false)
                tree.select(items().first()) shouldBe NavigationResult.NotFound
                allowed.value = true
                testCoroutineScheduler.runCurrent()
                items().map { item -> item.isEnabled } shouldBe listOf(true, true, true, true)
                tree.select(items().first()).isSuccess shouldBe true
            }
        }

        test("marks a toggle, which gets the state it should have") {
            val wrapped = MutableStateFlow(false)
            val state = wrapped.asLiveValue()
            val bar = menu(Bar) {
                toggle(id = WRAP, label = LABEL, isOn = { _ -> state }) { _, isOn -> wrapped.value = isOn }
                toggle(id = "app.fixed", label = Message.of(LABEL), isOn = { _ -> state }) { _, _ -> }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                tree.action().mark shouldBe MenuMark.Check
                tree.run(tree.action()) shouldBe true
                testCoroutineScheduler.runCurrent()
                statesOf(tree) shouldBe listOf(
                    "Action(0, app.wrap, enabled=true, on=true)",
                    "Action(1, app.fixed, enabled=true, on=true)",
                )
                tree.run(tree.action(1)) shouldBe true
                tree.run(tree.action()) shouldBe true
                wrapped.value shouldBe false
            }
        }

        test("marks the choice that is selected, which can be chosen again") {
            val chosen = MutableStateFlow("name")
            val named = MutableStateFlow(true).asLiveValue()
            val sized = MutableStateFlow(false).asLiveValue()
            val bar = menu(Bar) {
                choice(id = "sort.name", label = LABEL, isSelected = { _ -> named }) { _ -> chosen.value = "named" }
                choice(id = "sort.size", label = Message.of(LABEL), isSelected = { _ -> sized }) { _ ->
                    chosen.value = "size"
                }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                List(size = 2) { index -> tree.action(index).mark } shouldBe List(size = 2) { MenuMark.Choice }
                List(size = 2) { index -> tree.action(index).isOn } shouldBe listOf(true, false)
                tree.run(tree.action()) shouldBe true
                chosen.value shouldBe "named"
                tree.run(tree.action(1)) shouldBe true
                chosen.value shouldBe "size"
            }
        }

        test("is asked for once for each window") {
            val asked = MutableStateFlow(emptyList<WindowHandle>())
            val wrapped = MutableStateFlow(false)
            val bar = menu(Bar) {
                toggle(
                    id = WRAP,
                    label = LABEL,
                    isOn = { window ->
                        asked.update { found -> found + window }
                        wrapped.asLiveValue()
                    },
                ) { _, _ -> }
            }
            desk {
                val first = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val second = router.open(kindOf("other")).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val trees = listOf(treeOf(first, bar), treeOf(second, bar))
                testCoroutineScheduler.runCurrent()
                wrapped.value = true
                testCoroutineScheduler.runCurrent()
                trees.map { tree -> tree.action().isOn } shouldBe listOf(true, true)
                asked.value shouldBe listOf(first, second)
            }
        }

        test("that fails disables only its entry") {
            val bar = menu(Bar) {
                action(id = SAVE, label = LABEL, isEnabled = { _ -> error("secret") }) { _ -> }
                toggle(id = WRAP, label = LABEL, isOn = { _ -> UnreadableFlag.asLiveValue() }) { _, _ -> }
                action(id = "app.print", label = LABEL) { _ -> }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                testCoroutineScheduler.runCurrent()
                List(size = 3) { index -> tree.action(index).isEnabled } shouldBe listOf(false, false, true)
                tree.run(tree.action(1)) shouldBe false
                val calls = journal.contained.value
                calls.map { found -> found.first }.toSet() shouldBe setOf(ForeignCall.MenuState)
            }
        }
    }

    context("a command") {
        test("carries its action and follows its mark") {
            val open = MutableStateFlow(false)
            val bar = menu(Bar) {
                command(Close)
                command(Close, label = Message.of(LABEL), isOn = { _ -> open.asLiveValue() })
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                val nodes = tree.nodes.value.map { node -> node.shouldBeInstanceOf<MenuNode.Command>() }
                nodes.map { node -> node.action } shouldBe listOf(Close, Close)
                nodes.map { node -> node.label.literal } shouldBe listOf("Close", LABEL)
                nodes.map { node -> node.mark } shouldBe listOf(null, MenuMark.Check)
                open.value = true
                testCoroutineScheduler.runCurrent()
                statesOf(tree) shouldContain "Command(1, app.close, on=true)"
            }
        }
    }
})
