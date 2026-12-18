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

package com.davils.kiro.gallery.navigation

import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.fixture.withGallery
import com.davils.kiro.gallery.page.GalleryCategory
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private suspend fun nodes(): List<MenuNode> = withGallery { router, window ->
    val menu = checkNotNull(router.menuOf(window = window, key = DemoMenu))
    menu.nodes.value
}

class GallerySearchTest : FunSpec({
    context("search") {
        test("groups every demo by its category without a query") {
            val matches = matchesOf(nodes = nodes(), query = " ")
            val shown = demos.map { demo -> demo.category }.toSet()
            val categories = GalleryCategory.entries.filter { category -> category in shown }

            matches.values.sumOf { found -> found.size } shouldBe demos.size
            matches.keys.map { group -> group.label } shouldBe categories.map { category -> category.label }
        }

        test("finds demos by name and by category") {
            val menus = matchesOf(nodes = nodes(), query = "menu").values.flatten()
            menus.map { item -> item.label } shouldBe
                listOf("Context Menu", "Dropdown Menu", "Menu Bar", "Menu Sidebar", "Menubar", "Navigation Menu")
            matchesOf(nodes = nodes(), query = "conversation").keys.map { group -> group.label } shouldBe
                listOf(GalleryCategory.Conversation.label)
        }

        test("finds no active item before a demo is open") {
            activeIdOf(nodes()) shouldBe null
        }
    }
})
