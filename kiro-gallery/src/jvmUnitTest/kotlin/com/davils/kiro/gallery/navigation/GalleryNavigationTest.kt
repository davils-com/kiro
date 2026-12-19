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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.fixture.withGallery
import com.davils.kiro.gallery.page.GalleryCategory
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private const val NAVIGATION: String = "navigation"

private const val PAGINATION: String = "/navigation/pagination"

private const val UNKNOWN: String = "/navigation/no-such-demo"

private val WAIT = 5.seconds

private fun linkOf(text: String): RouteLink = checkNotNull(RouteLink.parse(text).getOrNull())

class GalleryNavigationTest : FunSpec({
    context("routes") {
        test("give every demo its own address under its category") {
            val links = demos.map { demo -> Demo.linkOf(routeOf(demo))?.text }

            Demo.linkOf(DemoRoute(category = NAVIGATION, slug = "breadcrumb"))?.text shouldBe "/navigation/breadcrumb"
            links.distinct() shouldHaveSize demos.size
            demos.forEach { demo ->
                val link = checkNotNull(Demo.linkOf(routeOf(demo)))
                Demo.routeOf(link) shouldBe routeOf(demo)
            }
        }

        test("know no demo outside the registry") {
            Demo.routeOf(linkOf(UNKNOWN)) shouldBe null
            Demo.routeOf(linkOf("/nowhere/breadcrumb")) shouldBe null
            demoOrNull(DemoRoute(category = "forms", slug = "breadcrumb")) shouldBe null
            categoryOrNull(NAVIGATION)?.label shouldBe "Navigation"
        }

        test("name every demo and the other pages") {
            Demo.titleOf(DemoRoute(category = NAVIGATION, slug = "pagination")).literal shouldBe "Pagination"
            Demo.titleOf(DemoRoute(category = NAVIGATION, slug = "missing")).literal shouldBe "missing"
            Home.titleOf(HomeRoute) shouldBe GalleryTexts.page.overview
            Missing.titleOf(MissingRoute) shouldBe GalleryTexts.page.missing
            DemoRoute(category = "a", slug = "b").toString() shouldBe "DemoRoute(a/b)"
        }
    }

    context("router") {
        test("lists one group per category and one item per demo") {
            withGallery { router, window ->
                val nodes = checkNotNull(router.menuOf(window = window, key = DemoMenu)).nodes.value
                val groups = nodes.filterIsInstance<MenuNode.Group>()

                val shown = demos.map { demo -> demo.category }.toSet()
                val categories = GalleryCategory.entries.filter { category -> category in shown }
                groups.map { group -> group.label } shouldBe categories.map { category -> category.title }
                groups.sumOf { group -> group.children.size } shouldBe demos.size
            }
        }

        test("opens deep links and falls back for unknown demos") {
            withGallery { router, window ->
                val target = LinkTarget.Window(window.id)
                val pages = window.pages
                router.links.open(text = PAGINATION, target = target).isSuccess shouldBe true
                val opened = pages.stack.value
                opened.entries.map { entry -> entry.destination } shouldBe listOf(Home, Demo)

                val _ = router.links.open(text = UNKNOWN, target = target)
                val fallen = pages.stack.value
                fallen.top?.destination shouldBe Missing
                pages.openHome().isSuccess shouldBe true
                pages.stack.value.entries shouldHaveSize 1
            }
        }

        test("keeps opening demos when the history is full") {
            withGallery { _, window ->
                val count = Limits.MAX_STACK_DEPTH + 2
                val pages = window.pages
                val results = (0 until count).map { index -> pages.openDemo(demos[index % demos.size]) }

                results.all { result -> result.isSuccess } shouldBe true
                val entries = pages.stack.value.entries
                entries.size shouldBe Limits.MAX_STACK_DEPTH
                entries.first().destination shouldBe Home
            }
        }

        test("opens a second window with its own back stack") {
            withGallery { router, window ->
                router.windows.open(MainWindow).shouldBeInstanceOf<WindowOpenResult.Opened>()
                val windows = withTimeout(WAIT) { router.windows.windows.first { open -> open.size == 2 } }
                val second = windows.first { open -> open.id != window.id }

                window.pages.openDemo(demos.first()).isSuccess shouldBe true
                window.pages.stack.value.entries shouldHaveSize 2
                second.pages.stack.value.entries shouldHaveSize 1
            }
        }
    }
})
