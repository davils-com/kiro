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
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.gallery.page.GalleryDemo

internal suspend fun PageRouter.trimmed() {
    val entries = stack.value.entries
    val first = entries.firstOrNull() ?: return
    if (entries.size < Limits.MAX_STACK_DEPTH) return
    val _ = backTo(first.id)
}

internal suspend fun PageRouter.openDemo(demo: GalleryDemo): NavigationResult {
    trimmed()
    return navigate(Demo, routeOf(demo)) { launch = Launch.SingleTop }
}

internal suspend fun PageRouter.openHome(): NavigationResult = navigate(Home, HomeRoute) { launch = Launch.Reset }
