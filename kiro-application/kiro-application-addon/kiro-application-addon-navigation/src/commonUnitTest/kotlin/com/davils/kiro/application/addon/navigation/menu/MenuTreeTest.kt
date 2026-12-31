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
import com.davils.kiro.application.addon.navigation.fixture.LostBadge
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val ADMIN: String = "servers.admin"

private const val ALICE: String = "alice"

private const val DEPTH: Int = 3

private const val UNREAD: Int = 3

private const val SAVE_ID: String = "app.save"

private const val SECRET: String = "s3cr3t"

private val Sidebar: MenuKey = menuKey("sidebar")

private val Admins: Destination<ProjectRoute, NoController> = screen(id = "admin", sample = PROJECT) { requires(ADMIN) }

private fun WindowHandle.depth(): Int = pages.stack.value.entries.size

private fun List<MenuNode>.ids(): List<String> = map { node -> node.id }

private fun List<MenuNode>.item(index: Int): MenuNode.Item = get(index).shouldBeInstanceOf<MenuNode.Item>()

class MenuTreeTest : FunSpec({
    coroutineTestScope = true

    context("a menu tree") {
        test("shows items, groups and separators in order with their labels and icons") {
            val sidebar = menu(Sidebar) {
                item(
                    destination = Home,
                    label = "Home",
                    icon = IconKey("house"),
                    shortcut = shortcut("H", KeyModifier.Primary),
                )
                separator()
                group(label = "Servers", icon = IconKey("server")) {
                    item(ServerRoute(id = 1))
                    item(ServerRoute(id = 2), label = "Second")
                }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val nodes = tree.nodes.value
                nodes.ids() shouldBe listOf("0", "1", "2")
                val home = nodes.item(0)
                home.label.literal shouldBe "Home"
                home.icon shouldBe IconKey("house")
                home.shortcut?.defaultsOn() shouldBe listOf(sequence(shortcut("H", KeyModifier.Primary)))
                home.shortcut?.id shouldBe "navigation.open.${Home.id}"
                home.isActive shouldBe true
                home.isEnabled shouldBe true
                nodes[1].shouldBeInstanceOf<MenuNode.Separator>()
                val group = nodes[2].shouldBeInstanceOf<MenuNode.Group>()
                group.label.literal shouldBe "Servers"
                group.icon shouldBe IconKey("server")
                group.isActive shouldBe false
                group.children.ids() shouldBe listOf("2.0", "2.1")
                group.children
                    .item(0)
                    .label
                    .literal shouldBe "Server 1"
                group.children
                    .item(1)
                    .label
                    .literal shouldBe "Second"
                tree.key shouldBe Sidebar
                tree.toString() shouldBe "MenuTree(sidebar, entries=3)"
            }
        }

        test("navigates when an item is selected and follows the top page") {
            val sidebar = menu(Sidebar) {
                item(Home)
                item(ServerRoute(id = 1))
                item(ServerRoute(id = 2))
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                tree.select(tree.nodes.value.item(1)).isSuccess shouldBe true
                testCoroutineScheduler.runCurrent()
                val nodes = tree.nodes.value
                nodes.map { node -> (node as MenuNode.Item).isActive } shouldBe listOf(false, true, false)
                tree.select(nodes.item(1)).isSuccess shouldBe true
                window.depth() shouldBe 2
                tree.select(nodes.item(0)).isSuccess shouldBe true
                window.depth() shouldBe DEPTH
            }
        }

        test("shows only what the principal may see") {
            val access = Access(principal(ALICE))
            val sidebar = menu(Sidebar) {
                item(Home)
                separator()
                group(label = "Admin") { item(PROJECT) }
                separator()
                separator()
                action(id = "servers.purge", label = "Purge", roles = setOf(ADMIN)) { _ -> }
                separator()
            }
            desk(Admins, options = DeskOptions(access = access)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                tree.nodes.value.ids() shouldBe listOf("0")
                access.principal.value = principal(ALICE, ADMIN)
                testCoroutineScheduler.runCurrent()
                tree.nodes.value.ids() shouldBe listOf("0", "1", "2", "3", "5")
                val admin = tree.nodes.value[2].shouldBeInstanceOf<MenuNode.Group>()
                admin.children
                    .item(0)
                    .label
                    .literal shouldBe "admin"
                tree.nodes.value
                    .last()
                    .shouldBeInstanceOf<MenuNode.Action>()
                    .name shouldBe "servers.purge"
            }
        }

        test("shows a command only to whom the roles of its action allow it") {
            val access = Access(principal(ALICE))
            val wipe = shortcutAction(id = "servers.wipe", title = "Wipe") { roles(ADMIN) }
            desk(options = DeskOptions(access = access)) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, menu(Sidebar) { command(wipe) })
                tree.nodes.value shouldBe emptyList()
                access.principal.value = principal(ALICE, ADMIN)
                testCoroutineScheduler.runCurrent()
                val command = tree.nodes.value.single()
                command.shouldBeInstanceOf<MenuNode.Command>().action shouldBe wipe
                access.principal.value = null
                testCoroutineScheduler.runCurrent()
                tree.nodes.value shouldBe emptyList()
            }
        }

        test("follows the badges") {
            val unread = MutableStateFlow<Badge?>(null)
            val sidebar = menu(Sidebar) { item(Home, badge = unread) }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                tree.nodes.value
                    .item(0)
                    .badge shouldBe null
                unread.value = Badge.Count(value = UNREAD)
                testCoroutineScheduler.runCurrent()
                tree.nodes.value
                    .item(0)
                    .badge shouldBe Badge.Count(value = UNREAD)
                unread.value = Badge.Dot
                testCoroutineScheduler.runCurrent()
                tree.nodes.value
                    .item(0)
                    .badge shouldBe Badge.Dot
            }
        }

        test("keeps the last badge and follows the others when the source of one fails") {
            val unread = MutableStateFlow<Badge?>(null)
            val sidebar = menu(Sidebar) {
                item(Home, badge = LostBadge)
                item(ServerRoute(id = 1), badge = unread)
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                testCoroutineScheduler.runCurrent()
                unread.value = Badge.Count(value = UNREAD)
                testCoroutineScheduler.runCurrent()
                val nodes = tree.nodes.value
                listOf(nodes.item(0).badge, nodes.item(1).badge) shouldBe listOf(Badge.Dot, Badge.Count(value = UNREAD))
            }
        }

        test("marks an item disabled that the window may not show and refuses to select it") {
            val sidebar = menu(Sidebar) {
                item(ServerRoute(id = 1))
                item(SearchRoute(text = SECRET, page = null))
            }
            desk(Search) {
                val main = kindOf { destinations(Home, Search) }
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val server = tree.nodes.value.item(0)
                server.isEnabled shouldBe false
                tree.select(server) shouldBe NavigationResult.NotFound
                tree.nodes.value
                    .item(1)
                    .isEnabled shouldBe true
                tree.nodes.value
                    .item(1)
                    .label
                    .literal shouldBe "search"
            }
        }

        test("shows a route of no destination disabled") {
            val sidebar = menu(Sidebar) { item(PROJECT) }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val project = tree.nodes.value.item(0)
                project.isEnabled shouldBe false
                project.label.literal shouldBe ""
                tree.select(project) shouldBe NavigationResult.NotFound
            }
        }

        test("runs actions contained and only its own") {
            val ran = MutableStateFlow<List<PageRouter>>(emptyList())
            val sidebar = menu(Sidebar) {
                action(id = SAVE_ID, label = "Save") { pages -> ran.value = ran.value + pages }
                action(id = "app.fail", label = "Fail") { _ -> error(SECRET) }
            }
            val other = menu(Sidebar) { action(id = SAVE_ID, label = "Save") { _ -> } }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val foreign = treeOf(window, other)
                val nodes = tree.nodes.value
                tree.run(nodes[0].shouldBeInstanceOf<MenuNode.Action>()) shouldBe true
                ran.value shouldBe listOf(window.pages)
                tree.run(nodes[1].shouldBeInstanceOf<MenuNode.Action>()) shouldBe false
                tree.run(foreign.nodes.value[0].shouldBeInstanceOf<MenuNode.Action>()) shouldBe false
            }
        }

        test("merges the menus of one key in order") {
            val first = menu(Sidebar) { item(Home) }
            val second = menu(Sidebar) { item(ServerRoute(id = 1)) }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, first, second)
                tree.nodes.value.map { node -> (node as MenuNode.Item).label.literal } shouldBe listOf(
                    "home",
                    "Server 1",
                )
            }
        }

        test("shows nothing of labels or routes") {
            val sidebar = menu(Sidebar) {
                item(SearchRoute(text = SECRET, page = null), label = SECRET)
                group(label = SECRET) { item(Home) }
                separator()
                action(id = SAVE_ID, label = SECRET) { _ -> }
            }
            desk(Search) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val tree = treeOf(window, sidebar)
                val text = tree.nodes.value.joinToString() + sidebar + tree
                text shouldNotContain SECRET
                text shouldBe "Item(0, active=false, enabled=true), Group(1, children=1, active=true), " +
                    "Separator(2), Action(3, app.save, enabled=true, on=false)" +
                    "Menu(sidebar, entries=4)MenuTree(sidebar, entries=4)"
                Badge.Text(SECRET).toString() shouldBe "Text"
            }
        }
    }
})
