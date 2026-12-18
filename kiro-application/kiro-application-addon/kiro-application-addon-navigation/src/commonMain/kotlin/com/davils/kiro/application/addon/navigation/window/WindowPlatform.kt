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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.route.RouteLink

/**
 * What the platform the application runs on can do with windows, implemented by the module that renders them.
 *
 * On the desktop every window of the router is a window of its own, so [isMultiWindow] is true. In the browser the
 * application has one window: [isMultiWindow] is false, and a second window opens as a new browser tab through
 * [openExternal] with the deep link of its route, which [WindowRouter.open] answers with
 * [WindowOpenResult.External].
 *
 * Implementations must be thread-safe.
 *
 * @since 1.0.0
 */
public interface WindowPlatform {
    /**
     * Whether the router may hold more than one window.
     *
     * @since 1.0.0
     */
    public val isMultiWindow: Boolean

    /**
     * Opens [link] outside the application, such as in a new browser tab; called only when [isMultiWindow] is
     * false and a window is open already.
     *
     * @param link the deep link of the route the window would have shown.
     * @return whether the link was opened.
     * @since 1.0.0
     */
    public suspend fun openExternal(link: RouteLink): Boolean

    /**
     * The platforms of the navigation.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A platform with any number of windows that opens nothing outside the application, such as the desktop;
         * the default of a navigation.
         *
         * @since 1.0.0
         */
        public val MULTIPLE: WindowPlatform = object : WindowPlatform {
            override val isMultiWindow: Boolean get() = true

            override suspend fun openExternal(link: RouteLink): Boolean = false

            override fun toString(): String = "WindowPlatform(multiple)"
        }
    }
}
