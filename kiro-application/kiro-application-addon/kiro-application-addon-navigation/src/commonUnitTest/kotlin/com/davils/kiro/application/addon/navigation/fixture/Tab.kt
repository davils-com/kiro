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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class Tab(private val isOpening: Boolean = true, private val failure: Throwable? = null) : WindowPlatform {
    val links: MutableStateFlow<List<RouteLink>> = MutableStateFlow(emptyList())

    override val isMultiWindow: Boolean get() = false

    override suspend fun openExternal(link: RouteLink): Boolean {
        links.update { found -> found + link }
        failure?.let { cause -> throw cause }
        return isOpening
    }
}
