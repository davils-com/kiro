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

package com.davils.kiro.gallery.page

import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.gallery.navigation.openDemo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class OverviewController(private val pages: PageRouter, private val scope: CoroutineScope) :
    Controller<Unit>(initial = Unit) {
    fun open(demo: GalleryDemo) {
        val _ = scope.launch { val _ = pages.openDemo(demo) }
    }
}
