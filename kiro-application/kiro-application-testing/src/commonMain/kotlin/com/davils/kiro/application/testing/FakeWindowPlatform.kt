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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.testing.internal.Log
import kotlinx.coroutines.flow.StateFlow

/**
 * A [WindowPlatform] for tests that records the links the router opened outside the application.
 *
 * With [isMultiWindow] `false` it stands for the browser: the router opens a second window through [openExternal],
 * which records the link and answers [isOpeningExternal].
 *
 * Thread-safe.
 *
 * @property isMultiWindow whether every window of the router is a window of its own, as on the desktop.
 * @param isOpeningExternal what [openExternal] answers.
 * @since 1.0.0
 */
public class FakeWindowPlatform(
    override val isMultiWindow: Boolean = true,
    private val isOpeningExternal: Boolean = true,
) : WindowPlatform {
    private val log: Log<RouteLink> = Log()

    /**
     * The links the router opened outside the application, in order.
     *
     * @since 1.0.0
     */
    public val links: StateFlow<List<RouteLink>> = log.all

    override suspend fun openExternal(link: RouteLink): Boolean {
        log.add(link)
        return isOpeningExternal
    }

    override fun toString(): String = "FakeWindowPlatform(isMultiWindow=$isMultiWindow, links=${links.value.size})"
}
