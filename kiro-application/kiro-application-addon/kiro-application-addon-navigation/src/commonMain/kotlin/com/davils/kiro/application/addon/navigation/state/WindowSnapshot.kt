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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.state

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * One window of a [NavigationSnapshot]: its kind, the links of its stack from the bottom up and where it was on the
 * desktop.
 *
 * @property kind the id of the window kind.
 * @property geometry where the window was on the desktop, as its renderer reported it last; `null` when it reported
 *   none, such as in a browser.
 * @since 1.0.0
 */
public class WindowSnapshot internal constructor(
    public val kind: String,
    links: List<RouteLink>,
    public val geometry: WindowGeometry? = null,
) {
    /**
     * The links of the stack, the bottom first.
     *
     * @since 1.0.0
     */
    public val links: List<RouteLink> = links.immutableList()

    /**
     * Shows the kind, the count of the links and the geometry, never a link.
     *
     * @return the window as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowSnapshot($kind, links=${links.size}, geometry=${geometry ?: "none"})"
}
