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

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.page.DemoController
import com.davils.kiro.gallery.page.DemoScreen
import com.davils.kiro.gallery.page.GalleryCategory
import com.davils.kiro.gallery.page.GalleryDemo
import com.davils.kiro.gallery.page.MissingController
import com.davils.kiro.gallery.page.MissingScreen
import com.davils.kiro.gallery.page.OverviewController
import com.davils.kiro.gallery.page.OverviewScreen
import com.davils.kiro.gallery.texts.GalleryTexts

internal val DemoMenu: MenuKey = menuKey(id = "demos")

internal val Home: Destination<HomeRoute, OverviewController> = destination(id = "home", path = "") {
    decode { HomeRoute }
    title { _ -> GalleryTexts.page.overview }
    controller { context -> OverviewController(pages = context.pages, scope = context.scope) }
    content { controller -> OverviewScreen(controller) }
}

internal val Demo: Destination<DemoRoute, DemoController> = destination(id = "demo", path = "{category}/{demo}") {
    val category = parameter(name = "category", type = ParameterTypes.Text)
    val demo = parameter(name = "demo", type = ParameterTypes.Text)
    encode { route ->
        set(category, route.category)
        set(demo, route.slug)
    }
    decode { routeOf(demoAt(category = get(category), slug = get(demo))) }
    title { route -> demoOrNull(route)?.name ?: route.slug }
    controller { context ->
        DemoController(demo = demoAt(category = context.route.category, slug = context.route.slug))
    }
    content { controller ->
        val demo by controller.state.collectAsState()
        DemoScreen(demo)
    }
}

internal val Missing: Destination<MissingRoute, MissingController> = destination(id = "missing", path = "missing") {
    decode { MissingRoute }
    title { _ -> GalleryTexts.page.missing }
    controller { context -> MissingController(pages = context.pages, scope = context.scope) }
    content { controller -> MissingScreen(controller) }
}

internal val MainWindow: WindowKind<NoController> = windowKind(id = "main") {
    start(Home)
    instances = WindowInstances.Multiple
    menus(DemoMenu)
}

internal fun routeOf(demo: GalleryDemo): DemoRoute = DemoRoute(category = demo.category.slug, slug = demo.slug)

internal fun demoOrNull(route: DemoRoute): GalleryDemo? = demos.firstOrNull { demo ->
    demo.category.slug == route.category && demo.slug == route.slug
}

internal fun categoryOrNull(slug: String): GalleryCategory? =
    GalleryCategory.entries.firstOrNull { category -> category.slug == slug }

private fun demoAt(category: String, slug: String): GalleryDemo =
    checkNotNull(demoOrNull(DemoRoute(category = category, slug = slug))) { "The gallery has no such demo" }
