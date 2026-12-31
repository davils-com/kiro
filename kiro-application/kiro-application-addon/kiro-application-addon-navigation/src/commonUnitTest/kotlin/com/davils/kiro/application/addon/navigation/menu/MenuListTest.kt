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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.domain.asLiveValue
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

private const val OPEN: String = "recent.open"

private const val BROKEN: String = "broken"

private val Bar: MenuKey = menuKey("bar")

private fun labelOf(node: MenuNode): String = (node as? MenuNode.Action)?.run { label.literal } ?: "$node"

private fun labelsOf(tree: MenuTree): List<String> = tree.nodes.value.map(::labelOf)

private fun recent(names: StateFlow<List<String>>, onOpen: (String) -> Unit = {}): Menu = menu(Bar) {
    action(id = "app.new", label = "New") { _ -> }
    entries({ _ -> names.asLiveValue() }) { name -> action(id = OPEN, label = name) { _ -> onOpen(name) } }
    action(id = "app.quit", label = "Quit") { _ -> }
}

class MenuListTest : FunSpec({
    coroutineTestScope = true

    context("the entries of a list") {
        test("stand at their place and follow the list") {
            val names = MutableStateFlow(listOf("a"))
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, recent(names))
                labelsOf(tree) shouldBe listOf("New", "a", "Quit")
                names.value = listOf("b", "a")
                testCoroutineScheduler.runCurrent()
                labelsOf(tree) shouldBe listOf("New", "b", "a", "Quit")
                names.value = emptyList()
                testCoroutineScheduler.runCurrent()
                labelsOf(tree) shouldBe listOf("New", "Quit")
            }
        }

        test("still run after the list changed around them, and no more once they are gone") {
            val names = MutableStateFlow(listOf("a"))
            val opened = MutableStateFlow(emptyList<String>())
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, recent(names) { name -> opened.update { found -> found + name } })
                val shown = tree.nodes.value[1].shouldBeInstanceOf<MenuNode.Action>()
                names.value = listOf("b", "a")
                testCoroutineScheduler.runCurrent()
                tree.run(shown) shouldBe true
                names.value = listOf("b")
                testCoroutineScheduler.runCurrent()
                tree.run(shown) shouldBe false
                opened.value shouldBe listOf("a")
            }
        }

        test("follow the state of each of them") {
            val names = MutableStateFlow(listOf("a"))
            val current = MutableStateFlow(false)
            val bar = menu(Bar) {
                group(label = "Recent") {
                    entries({ _ -> names.asLiveValue() }) { name ->
                        choice(id = OPEN, label = name, isSelected = { _ -> current.asLiveValue() }) { _ -> }
                    }
                }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, bar)
                names.value = listOf("b", "a")
                testCoroutineScheduler.runCurrent()
                current.value = true
                testCoroutineScheduler.runCurrent()
                val top = tree.nodes.value
                val group = top.single().shouldBeInstanceOf<MenuNode.Group>()
                val states = group.children.map { node -> node.shouldBeInstanceOf<MenuNode.Action>().isOn }
                states shouldBe listOf(true, true)
            }
        }

        test("show the first elements up to the limit, each one once") {
            val names = MutableStateFlow(listOf("a", "a", "b", "c", "d"))
            val bar = menu(Bar) {
                entries({ _ -> names.asLiveValue() }, limit = 3) { name -> action(id = OPEN, label = name) { _ -> } }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                labelsOf(treeOf(window, bar)) shouldBe listOf("a", "b", "c")
            }
        }

        test("lose only what fails") {
            val names = MutableStateFlow(listOf("a", BROKEN, "", "b"))
            val bar = menu(Bar) {
                entries({ _ -> names.asLiveValue() }) { name ->
                    check(name != BROKEN) { "secret" }
                    action(id = OPEN, label = name) { _ -> }
                }
                entries({ _ -> error("secret") }) { _: String -> }
                val list = names.asLiveValue()
                entries({ _ -> list }) { name -> entries({ _ -> list }) { _ -> action(OPEN, label = name) { _ -> } } }
                action(id = "app.quit", label = "Quit") { _ -> }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                labelsOf(treeOf(window, bar)) shouldBe listOf("a", "b", "Quit")
                val calls = journal.contained.value
                calls.map { found -> found.first }.toSet() shouldBe setOf(ForeignCall.MenuState)
            }
        }

        test("refuse a limit no menu can have") {
            listOf(0, Limits.MAX_MENU_ENTRIES + 1).forEach { limit ->
                shouldThrow<IllegalArgumentException> {
                    menu(Bar) { entries({ _ -> MutableStateFlow(listOf("a")).asLiveValue() }, limit = limit) { _ -> } }
                }
            }
        }
    }
})
