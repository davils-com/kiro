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
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private suspend fun nodes(): List<MenuNode> = withGallery { router, window ->
    val menu = checkNotNull(router.menuOf(window = window, key = DemoMenu))
    menu.nodes.value
}

private fun List<MenuNode>.groups(): List<MenuNode.Group> = filterIsInstance<MenuNode.Group>()

private fun MenuNode.Group.labels(): List<String?> {
    val items = children.filterIsInstance<MenuNode.Item>()
    return items.map { item -> item.label.literal }
}

class GallerySearchTest : FunSpec({
    context("search") {
        test("filters nothing without a query") {
            searchOf(query = " ", formats = Formats(Language.Root)) shouldBe null
            searchOf(query = "", formats = Formats(Language.Root)) shouldBe null
        }

        test("finds demos by name, ignoring case, and whole categories by their name") {
            val groups = nodes().groups()
            val byName = checkNotNull(searchOf(query = " MENU ", formats = Formats(Language.Root)))
            val menus = groups.flatMap { group -> group.children.filter(byName) }
            menus.map { item -> (item as MenuNode.Item).label.literal } shouldBe
                listOf("Breadcrumb", "Menu", "Navigation Bars", "Navigation Menu", "Sidebar")
            val bySection = checkNotNull(searchOf(query = "drawer", formats = Formats(Language.Root)))
            val sheets = groups.flatMap { group -> group.children.filter(bySection) }
            sheets.map { item -> (item as MenuNode.Item).label.literal } shouldBe listOf("Sheet")
            val byCategory = checkNotNull(searchOf(query = "conversation", formats = Formats(Language.Root)))
            val categories = groups.filter(byCategory)
            categories.map { group -> group.label } shouldBe listOf(GalleryCategory.Conversation.title)
            val conversation = categories.single()
            conversation.labels().size shouldBe demos.count { demo -> demo.category == GalleryCategory.Conversation }
        }
    }
})
