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
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcut
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SIDEBAR: String = "sidebar"

private const val SAVE: String = "Save"

private const val SAVE_ID: String = "app.save"

private const val SERVER: String = "server"

private val Sidebar: MenuKey = menuKey(SIDEBAR)

private const val NAMED_KEYS: Int = 51

private const val EXPECTED_ENTRIES: Int = 3

class MenuDescriptionTest : FunSpec({
    context("a menu description") {
        test("is refused with an invalid key, label, icon or role") {
            codesOf { menu(menuKey("Side Bar")) { item(Home) } } shouldBe setOf(ViolationCodes.INVALID_ID)
            codesOf { menu(Sidebar) { item(Home, label = " ") } } shouldBe setOf(ViolationCodes.INVALID_LABEL)
            codesOf {
                menu(Sidebar) { item(Home, label = "x".repeat(Limits.MAX_TITLE_LENGTH + 1)) }
            } shouldBe setOf(ViolationCodes.INVALID_LABEL)
            codesOf { menu(Sidebar) { item(Home, icon = IconKey("No Icon")) } } shouldBe setOf(
                ViolationCodes.INVALID_ICON,
            )
            codesOf {
                menu(Sidebar) { action(id = SAVE_ID, label = SAVE, roles = setOf("a b")) { _ -> } }
            } shouldBe setOf(ViolationCodes.INVALID_ROLE)
            codesOf {
                val roles = List(Limits.MAX_ROLES + 1) { index -> "role$index" }.toSet()
                menu(Sidebar) { action(id = SAVE_ID, label = SAVE, roles = roles) { _ -> } }
            } shouldBe setOf(ViolationCodes.TOO_MANY)
        }

        test("is refused with an item of a destination with parameters and no route") {
            codesOf { menu(Sidebar) { item(ServerPage) } } shouldBe setOf(ViolationCodes.MENU_ITEM_NEEDS_ROUTE)
        }

        test("is refused with a group of an invalid id or minimum") {
            codesOf { menu(Sidebar) { group(label = "More", id = "No Id") { item(Home) } } } shouldBe
                setOf(ViolationCodes.INVALID_ID)
            listOf(0, Limits.MAX_MENU_ENTRIES + 1).forEach { minimum ->
                codesOf { menu(Sidebar) { group(label = "More", minimum = minimum) { item(Home) } } } shouldBe
                    setOf(ViolationCodes.INVALID_MINIMUM)
            }
        }

        test("is refused with invalid or duplicate actions") {
            codesOf {
                menu(Sidebar) { action(id = "Save", label = SAVE) { _ -> } }
            } shouldBe setOf(ViolationCodes.INVALID_ID)
            codesOf {
                menu(Sidebar) {
                    action(id = SAVE_ID, label = SAVE) { _ -> }
                    group(label = "More") { action(id = SAVE_ID, label = SAVE) { _ -> } }
                }
            } shouldBe setOf(ViolationCodes.DUPLICATE_ACTION)
        }

        test("is refused with invalid or duplicate shortcuts") {
            codesOf { menu(Sidebar) { item(Home, shortcut = shortcut("ctrl")) } } shouldBe
                setOf(ViolationCodes.INVALID_SHORTCUT)
            codesOf { menu(Sidebar) { item(Home, shortcut = shortcut("ab")) } } shouldBe
                setOf(ViolationCodes.INVALID_SHORTCUT)
            codesOf { menu(Sidebar) { item(Home, shortcut = shortcut("7")) } } shouldBe
                setOf(ViolationCodes.INVALID_SHORTCUT)
            codesOf {
                menu(Sidebar) {
                    item(Home, shortcut = shortcut("S", KeyModifier.Primary))
                    action(id = SAVE_ID, label = SAVE, shortcut = shortcut("S", KeyModifier.Primary)) { _ -> }
                }
            } shouldBe setOf(ViolationCodes.DUPLICATE_SHORTCUT)
            menu(Sidebar) {
                item(Home, shortcut = shortcut("F12", KeyModifier.Shift))
                action(id = SAVE_ID, label = SAVE, shortcut = shortcut("S", KeyModifier.Primary)) { _ -> }
                action(id = "app.open", label = "Open", shortcut = shortcut("F7")) { _ -> }
            }.entries.size shouldBe EXPECTED_ENTRIES
        }

        test("is bounded in entries and depth") {
            codesOf {
                menu(Sidebar) { repeat(Limits.MAX_MENU_ENTRIES + 1) { item(Home) } }
            } shouldBe setOf(ViolationCodes.TOO_MANY)
            codesOf {
                menu(Sidebar) { nested(Limits.MAX_MENU_DEPTH) }
            } shouldBe setOf(ViolationCodes.MENU_TOO_DEEP)
            menu(Sidebar) { nested(Limits.MAX_MENU_DEPTH - 1) }.key shouldBe Sidebar
        }

        test("compares keys, icons, shortcuts and badges by value") {
            menuKey(SIDEBAR) shouldBe Sidebar
            menuKey(SIDEBAR).hashCode() shouldBe Sidebar.hashCode()
            menuKey("bar") shouldNotBe Sidebar
            Sidebar.toString() shouldBe "MenuKey(sidebar)"
            IconKey(SERVER) shouldBe IconKey(SERVER)
            IconKey(SERVER).hashCode() shouldBe IconKey(SERVER).hashCode()
            IconKey(SERVER) shouldNotBe IconKey("house")
            IconKey(SERVER).toString() shouldBe "IconKey(server)"
            val save = shortcut("S", KeyModifier.Shift, KeyModifier.Primary)
            save shouldBe shortcut("S", KeyModifier.Primary, KeyModifier.Shift)
            save.hashCode() shouldBe shortcut("S", KeyModifier.Primary, KeyModifier.Shift).hashCode()
            save shouldNotBe shortcut("S", KeyModifier.Primary)
            save shouldNotBe shortcut("T", KeyModifier.Primary, KeyModifier.Shift)
            save.toString() shouldBe "Shortcut(S, modifiers=[Primary, Shift])"
            Shortcut.NAMED_KEYS.size shouldBe NAMED_KEYS
            Badge.Count(2) shouldBe Badge.Count(2)
            Badge.Count(2).hashCode() shouldBe 2
            Badge.Count(2) shouldNotBe Badge.Count(value = 3)
            Badge.Count(2).toString() shouldBe "Count(2)"
            Badge.Dot.toString() shouldBe "Dot"
            Badge.Text("new") shouldBe Badge.Text("new")
            Badge.Text("new").hashCode() shouldBe "new".hashCode()
            Badge.Text("new") shouldNotBe Badge.Text("old")
        }

        test("names its entries by their ids in a text, never by a label") {
            val described = menu(Sidebar) {
                item(Home, label = SAVE)
                action(id = SAVE_ID, label = SAVE) { _ -> }
                command(shortcutAction(id = "app.print", title = SAVE))
                section(id = "own") { item(Home) }
            }
            val texts = described.entries.map { entry -> "$entry" }
            texts shouldBe listOf("Item(home)", "Action($SAVE_ID)", "Command(app.print)", "Section(own, entries=1)")
        }

        test("limits the menus of a window kind") {
            kindOf().menus shouldBe emptySet()
            kindOf { menus(Sidebar) }.menus shouldBe setOf(Sidebar)
        }
    }
})

private fun MenuBuilder.nested(depth: Int) {
    when (depth > 0) {
        true -> group(label = "Level") { nested(depth - 1) }
        false -> item(Home)
    }
}
