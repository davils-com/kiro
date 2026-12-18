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

package com.davils.kiro.application.addon.navigation.host

import com.davils.kiro.application.addon.navigation.host.internal.openTab
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowPlatform

/**
 * The [WindowPlatform] of an application in the browser: it holds one window, and a second window of the router opens
 * as a new browser tab at the deep link of its route.
 *
 * ```
 * install(Navigation) {
 *     platform = WebWindowPlatform()
 *     windows(MainWindow)
 * }
 * ```
 *
 * The tab opens with `noopener`, so that it shares nothing with the application; for the same reason the browser
 * does not tell whether it blocked the tab, and [openExternal] reports every link as opened.
 *
 * @property basePath the path the application is served under, such as `/console`, put before every link; empty
 *   when it is served at the root.
 * @since 1.0.0
 */
public class WebWindowPlatform(public val basePath: String = "") : WindowPlatform {
    override val isMultiWindow: Boolean get() = false

    override suspend fun openExternal(link: RouteLink): Boolean {
        openTab(basePath + link.text)
        return true
    }

    override fun toString(): String = "WebWindowPlatform"
}
