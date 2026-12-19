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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutContext
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val Side: MenuKey = menuKey("side")

private val Bar: MenuKey = menuKey("bar")

private val OpenHome: Shortcut = shortcut("H", KeyModifier.Primary)

private fun shortcutsOf(vararg menus: Menu): MenuShortcuts =
    MenuShortcuts(menus = menus.toList(), destinations = DestinationIndex(listOf(Home, ServerPage)))

private val MenuShortcuts.ids: List<String> get() = all.map { action -> action.id }

class MenuShortcutsTest : FunSpec({
    test("a destination is one action in every menu, so that its shortcut never meets itself") {
        val found = shortcutsOf(
            menu(Side) { item(Home, shortcut = OpenHome) },
            menu(Bar) { group("Go") { item(Home) } },
        )
        found.ids shouldBe listOf("navigation.open.${Home.id}")
        found.all.single().defaultsOn() shouldBe listOf(sequence(OpenHome))
    }

    test("a route is named by its menu, and only one of its class without a name of its own") {
        val described = menu(Side) {
            item(ServerRoute(id = 1))
            item(ServerRoute(id = 2), shortcut = OpenHome)
            item(ServerRoute(id = 3), id = "third")
        }
        val found = shortcutsOf(described)
        found.ids shouldBe listOf("navigation.menu.side.${ServerPage.id}", "third")
        "$found" shouldBe "MenuShortcuts(2)"
        found.of(described.entries.first()) shouldBe null
        found.of(described.entries[1])?.defaultsOn() shouldBe listOf(sequence(OpenHome))
    }

    test("an entry for a destination that is not there has no shortcut") {
        val described = menu(Side) { item(ServerRoute(id = 1), shortcut = OpenHome) }
        val found = MenuShortcuts(menus = listOf(described), destinations = DestinationIndex(listOf(Home)))
        found.all shouldBe emptyList()
        found.of(described.entries.single()) shouldBe null
    }

    test("the texts of the entries show ids and counts") {
        val described = menu(Side) {
            group("Go") { item(Home) }
            separator()
            action(id = "app.save", label = "Save") { _ -> }
        }
        described.entries.map { entry -> "$entry" } shouldBe listOf("Group(entries=1)", "Separator", "Action(app.save)")
        "${NamedEntry(entry = described.entries.last(), id = "a", title = Message.of("A"), described = null)}" shouldBe
            "NamedEntry(a)"
    }

    test("the titles of the entries are those of the menu, also when they are translated") {
        val open = Message.translated(id = "open", arguments = emptyList()) { formats -> "${formats.language}" }
        val found = shortcutsOf(
            menu(Side) {
                item(Home, label = open)
                item(ServerRoute(id = 1), label = open, id = "first")
                item(ServerRoute(id = 2), id = "second")
            },
        )
        found.all.map { action -> action.title } shouldBe listOf(open, open, Message.of("Server 2"))
    }

    test("two routes of a class with shortcuts need names") {
        val codes = codesOf {
            menu(Side) {
                item(ServerRoute(id = 1), shortcut = OpenHome)
                item(ServerRoute(id = 2), shortcut = shortcut("F2"))
            }
        }
        codes shouldBe setOf(ViolationCodes.DUPLICATE_ACTION)
        codesOf { menu(Side) { item(ServerRoute(id = 1), id = "No Name") } } shouldBe setOf(ViolationCodes.INVALID_ID)
    }

    test("an entry shows an action of the application as it is, but none of a context") {
        val save: ShortcutAction = shortcutAction(id = "save", title = "Save") { binding(shortcut("F2")) }
        val described = menu(Side) { action(save) { _ -> } }
        shortcutsOf(described).all.single() shouldBe save
        described.entries.single().label shouldBe Message.of("Save")
        val inner = shortcutAction(id = "remove", title = "Remove", context = shortcutContext("list", title = "List"))
        codesOf { menu(Side) { action(inner) { _ -> } } } shouldBe setOf(ViolationCodes.INVALID_SHORTCUT)
    }
})
