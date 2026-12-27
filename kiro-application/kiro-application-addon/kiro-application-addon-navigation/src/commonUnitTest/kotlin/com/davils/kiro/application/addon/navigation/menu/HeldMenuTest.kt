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

import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private val Sidebar: MenuKey = menuKey("sidebar")

class HeldMenuTest : FunSpec({
    coroutineTestScope = true

    context("the menu of a window that a condition holds") {
        test("runs and shows no action until the condition ends") {
            val runs = MutableStateFlow(0)
            val sidebar = menu(Sidebar) {
                item(ServerRoute(id = 1), badge = MutableStateFlow(Badge.Dot))
                action(id = "app.save", label = "Save") { _ -> runs.update { count -> count + 1 } }
            }
            val locked = MutableStateFlow(false)
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val action = tree.nodes.value[1].shouldBeInstanceOf<MenuNode.Action>()
                locked.value = true
                tree.run(action) shouldBe false
                testCoroutineScheduler.runCurrent()
                tree.run(action) shouldBe false
                tree.nodes.value shouldBe emptyList()
                runs.value shouldBe 0
                locked.value = false
                testCoroutineScheduler.runCurrent()
                tree.nodes.value.size shouldBe 2
                tree.run(action) shouldBe true
                runs.value shouldBe 1
            }
        }

        test("runs and shows what the condition allows") {
            val runs = MutableStateFlow(0)
            val sidebar = menu(Sidebar) {
                item(ServerRoute(id = 1))
                item(Home)
                action(id = "app.save", label = "Save") { _ -> }
                action(id = "app.sign-out", label = "Sign out") { _ -> runs.update { count -> count + 1 } }
            }
            val condition = conditionOf(MutableStateFlow(true)) {
                allow(ServerPage)
                allowAction("app.sign-out")
            }
            desk(Lock, options = DeskOptions(conditions = listOf(condition))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val nodes = treeOf(window, sidebar).nodes.value
                nodes.map { node -> node.id } shouldBe listOf("0", "3")
                val action = nodes.last().shouldBeInstanceOf<MenuNode.Action>()
                treeOf(window, sidebar).run(action) shouldBe true
                runs.value shouldBe 1
            }
        }
    }
})
