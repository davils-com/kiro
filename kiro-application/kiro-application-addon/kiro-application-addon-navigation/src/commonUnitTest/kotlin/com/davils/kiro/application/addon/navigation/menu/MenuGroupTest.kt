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
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ADMIN: String = "servers.admin"

private const val PLUGINS: String = "plugins"

private const val PLUGINS_LABEL: String = "Plugins"
private const val ADMINS: String = "admins"
private const val OUTER: String = "outer"
private const val INNER: String = "inner"

private val Sidebar: MenuKey = menuKey("sidebar")

private val Admins: Destination<ProjectRoute, NoController> = screen(id = "admin", sample = PROJECT) { requires(ADMIN) }

private fun outlined(nodes: List<MenuNode>): String = nodes.joinToString(separator = " ") { node ->
    when (node) {
        is MenuNode.Item -> node.label.literal.orEmpty()
        is MenuNode.Action -> node.name
        is MenuNode.Command -> node.action.id
        is MenuNode.Group -> "${node.label.literal.orEmpty()}(${outlined(node.children)})"
        is MenuNode.Separator -> "|"
    }
}

private fun labelOf(node: MenuNode): String = when (node) {
    is MenuNode.Item -> node.label.literal.orEmpty()
    is MenuNode.Group -> node.label.literal.orEmpty()
    is MenuNode.Action, is MenuNode.Command, is MenuNode.Separator -> ""
}

private fun idsOf(nodes: List<MenuNode>): List<String> = nodes.flatMap { node ->
    listOf(node.id) + idsOf((node as? MenuNode.Group)?.children.orEmpty())
}

private fun MenuBuilder.server(id: Int) {
    item(ServerRoute(id = id.toLong()), label = "s$id")
}

class MenuGroupTest : FunSpec({
    coroutineTestScope = true

    context("the groups of a menu tree") {
        test("are joined by their id on one level, also from other menus, and the first one names them") {
            val own = menu(Sidebar) {
                group(label = PLUGINS_LABEL, icon = IconKey("puzzle"), id = PLUGINS) {
                    server(1)
                    group(label = "Tools", id = "tools") { server(2) }
                }
                item(Home, label = "home")
            }
            val other = menu(Sidebar) {
                group(label = "Other", id = PLUGINS) {
                    group(label = "Ignored", id = "tools") { server(3) }
                    server(4)
                }
                group(label = PLUGINS_LABEL) { server(5) }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val nodes = treeOf(window, own, other).nodes.value
                outlined(nodes) shouldBe "Plugins(s1 Tools(s2 s3) s4) home Plugins(s5)"
                nodes.first().shouldBeInstanceOf<MenuNode.Group>().icon shouldBe IconKey("puzzle")
                val ids = idsOf(nodes)
                ids.toSet().size shouldBe ids.size
                ids.first() shouldBe PLUGINS
            }
        }

        test("keep the id of a named group while entries come before it") {
            val named: MenuBuilder.() -> Unit = { group(label = PLUGINS_LABEL, id = PLUGINS) { server(1) } }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val alone = treeOf(window, menu(Sidebar, named))
                val later = treeOf(window, menu(Sidebar) { server(2) }, menu(Sidebar, named))
                idsOf(alone.nodes.value).first() shouldBe PLUGINS
                idsOf(later.nodes.value) shouldContain PLUGINS
            }
        }

        test("give way to their entries below their minimum, on every level") {
            val sidebar = menu(Sidebar) {
                group(label = "one", minimum = 2) { server(1) }
                group(label = OUTER, minimum = 2) {
                    group(label = INNER, minimum = 2) {
                        server(2)
                        server(3)
                    }
                }
                group(label = "deep", minimum = 2) {
                    server(4)
                    separator()
                    group(label = "lonely", minimum = 2) { server(5) }
                }
                group(label = "kept") { server(6) }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val nodes = treeOf(window, sidebar).nodes.value
                outlined(nodes) shouldBe "s1 inner(s2 s3) deep(s4 | s5) kept(s6)"
                idsOf(nodes).toSet().size shouldBe idsOf(nodes).size
            }
        }

        test("count only the entries the principal may see") {
            val access = Access(principal("alice"))
            val sidebar = menu(Sidebar) {
                group(label = ADMINS, id = ADMINS, minimum = 2) {
                    item(Home, label = "home")
                    item(PROJECT, label = "project")
                }
            }
            desk(Admins, options = DeskOptions(access = access)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                outlined(tree.nodes.value) shouldBe "home"
                access.principal.value = principal("alice", ADMIN)
                testCoroutineScheduler.runCurrent()
                outlined(tree.nodes.value) shouldBe "admins(home project)"
                val nodes = tree.nodes.value
                val admins = nodes.first().shouldBeInstanceOf<MenuNode.Group>()
                val home = admins.children.first().shouldBeInstanceOf<MenuNode.Item>()
                tree.select(home).isSuccess shouldBe true
            }
        }

        test("are the way to an item") {
            val sidebar = menu(Sidebar) {
                group(label = OUTER) {
                    server(1)
                    group(label = INNER) { server(2) }
                }
                action(id = "save", label = "save") { _ -> }
                server(3)
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val nodes = treeOf(window, sidebar).nodes.value
                val trail = nodes.trailTo { item -> item.route == ServerRoute(id = 2) }
                trail.map(::labelOf) shouldBe listOf(OUTER, INNER, "s2")
                val alone = nodes.trailTo { item -> item.route == ServerRoute(id = 3) }
                alone.map(::labelOf) shouldBe listOf("s3")
                nodes.trailTo { item -> item.isActive } shouldBe emptyList()
            }
        }

        test("say whether they are open at first") {
            val sidebar = menu(Sidebar) {
                group(label = "open", isInitiallyOpen = true) { server(1) }
                group(label = "closed", isInitiallyOpen = false) { server(2) }
                group(label = "either") { server(3) }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val groups = treeOf(window, sidebar).nodes.value.filterIsInstance<MenuNode.Group>()
                groups.map { group -> group.isInitiallyOpen } shouldBe listOf(true, false, null)
            }
        }
    }
})
