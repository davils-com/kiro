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

import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.page.GalleryCategory

internal fun NavigationBuilder.gallery() {
    windows(MainWindow)
    destinations(Home, Demo, Missing)
    fallback(Missing, MissingRoute)
    overflow = StackOverflow.DropOldest
    menu(DemoMenu) {
        val byCategory = demos.groupBy { demo -> demo.category }
        GalleryCategory.entries.forEach { category ->
            val shown = byCategory[category].orEmpty()
            if (shown.isNotEmpty()) {
                group(label = category.label, icon = IconKey(category.icon.name)) {
                    shown.forEach { demo -> item(route = routeOf(demo), label = demo.name) }
                }
            }
        }
    }
}
