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

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Destination

/**
 * A window about to be opened, as the pipeline of the windows sees it.
 *
 * It names the kind and the destination of the top of its first back stack, never their routes.
 *
 * @property kind the kind of the window.
 * @property destination the destination the window opens with on top.
 * @property navigation why the window opens: [NavigationKind.Navigate] when it is opened, [NavigationKind.Link] for
 *   a deep link and [NavigationKind.Restore] for a snapshot.
 * @since 1.0.0
 */
public class WindowRequest internal constructor(
    public val kind: WindowKind<*>,
    public val destination: Destination<*, *>,
    public val navigation: NavigationKind,
) {
    /**
     * Shows the ids of the kind and of the destination, and why.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowRequest(${kind.id}, ${destination.id}, $navigation)"
}
