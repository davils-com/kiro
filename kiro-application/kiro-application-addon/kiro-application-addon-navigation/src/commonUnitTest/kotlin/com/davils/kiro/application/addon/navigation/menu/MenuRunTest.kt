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

import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.menu.internal.MenuRuns
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val ADMIN: String = "servers.admin"

private const val ALICE: String = "alice"

private val Sidebar: MenuKey = menuKey("sidebar")

private val Save: ShortcutAction = shortcutAction("app.save", title = "Save")

private fun menuOf(onSelect: suspend (PageRouter) -> Unit): Menu = menu(Sidebar) {
    action(id = "app.sync", label = "Sync", onSelect = onSelect)
}

private fun MenuTree.action(): MenuNode.Action = nodes.value.single().shouldBeInstanceOf<MenuNode.Action>()

class MenuRunTest : FunSpec({
    coroutineTestScope = true

    context("an action of a menu that runs") {
        test("goes on when whoever started it is gone") {
            val gate = CompletableDeferred<Unit>()
            val runs = MutableStateFlow(0)
            val menu = menuOf { _ ->
                gate.await()
                runs.update { count -> count + 1 }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                val starting = scope.launch { val _ = tree.run(tree.action()) }
                testCoroutineScheduler.runCurrent()
                starting.cancelAndJoin()
                gate.complete(Unit) shouldBe true
                testCoroutineScheduler.runCurrent()
                runs.value shouldBe 1
            }
        }

        test("goes on when its window closes") {
            val gate = CompletableDeferred<Unit>()
            val runs = MutableStateFlow(0)
            val menu = menuOf { _ ->
                gate.await()
                runs.update { count -> count + 1 }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                val running = scope.async { tree.run(tree.action()) }
                testCoroutineScheduler.runCurrent()
                val _ = router.close(window)
                gate.complete(Unit) shouldBe true
                running.await() shouldBe true
                runs.value shouldBe 1
            }
        }

        test("does not start a second time until it ended") {
            val gate = CompletableDeferred<Unit>()
            val runs = MutableStateFlow(0)
            val menu = menuOf { _ ->
                runs.update { count -> count + 1 }
                gate.await()
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                val running = scope.async { tree.run(tree.action()) }
                testCoroutineScheduler.runCurrent()
                val again = scope.async { tree.run(tree.action()) }
                testCoroutineScheduler.runCurrent()
                again.isCompleted shouldBe true
                again.await() shouldBe false
                runs.value shouldBe 1
                gate.complete(Unit) shouldBe true
                running.await() shouldBe true
                tree.run(tree.action()) shouldBe true
                runs.value shouldBe 2
            }
        }

        test("gets the pages of its window, whether a message or an action of the keyboard names it") {
            val started = MutableStateFlow(emptyList<PageRouter>())
            val menu = menu(Sidebar) {
                action(id = "app.sync", label = Message.of("Sync")) { pages -> started.update { all -> all + pages } }
                action(Save) { pages -> started.update { all -> all + pages } }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                val actions = tree.nodes.value.filterIsInstance<MenuNode.Action>()
                actions.map { action -> action.label.literal } shouldBe listOf("Sync", "Save")
                actions.map { action -> tree.run(action) } shouldBe listOf(true, true)
                started.value.map { pages -> pages === window.pages } shouldBe listOf(true, true)
            }
        }

        test("runs only for whom its roles allow") {
            val access = Access(principal(ALICE, ADMIN))
            val runs = MutableStateFlow(0)
            val menu = menu(Sidebar) {
                action(id = "app.purge", label = "Purge", roles = setOf(ADMIN)) { _ ->
                    runs.update { count -> count + 1 }
                }
            }
            desk(options = DeskOptions(access = access)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                val action = tree.action()
                tree.run(action) shouldBe true
                access.principal.value = principal(ALICE)
                tree.run(action) shouldBe false
                access.principal.value = null
                tree.run(action) shouldBe false
                runs.value shouldBe 1
            }
        }

        test("navigates from inside and gets the result") {
            val menu = menuOf { pages -> pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu)
                tree.run(tree.action()) shouldBe true
            }
        }

        test("is counted when it does not end in time") {
            val menu = menuOf { _ -> awaitCancellation() }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val runs = MenuRuns(scope)
                runs.finish() shouldBe 0
                val tree = treeOf(window, menu)
                val running = scope.async { runs.run(tree = tree, entry = MenuEntry.Separator) { awaitCancellation() } }
                testCoroutineScheduler.runCurrent()
                runs.toString() shouldBe "MenuRuns(running=1)"
                runs.finish() shouldBe 1
                running.await() shouldBe false
                runs.toString() shouldBe "MenuRuns(running=0)"
            }
        }
    }
})
