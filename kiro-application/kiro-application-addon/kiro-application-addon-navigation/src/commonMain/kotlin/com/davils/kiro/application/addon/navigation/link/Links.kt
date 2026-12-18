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

package com.davils.kiro.application.addon.navigation.link

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.window.WindowHandle

/**
 * Opens links inside the application, such as a deep link from the operating system or the address bar of the
 * browser, and writes the link of a window.
 *
 * A link opens a whole stack: the entry of every prefix of its path that a destination matches, from the root to
 * the link itself, below the start of the window kind. `/servers/3` opens the start, the destination of `/servers`
 * when there is one and the destination of `/servers/3`. Where several destinations match, the one with the most
 * literal segments wins. Every entry runs through the roles and route guards with
 * [com.davils.kiro.application.addon.navigation.guard.NavigationKind.Link], and a link
 * that no destination matches opens the fallback of the navigation.
 *
 * @since 1.0.0
 */
public interface Links {
    /**
     * Parses [text] strictly, as [RouteLink.parse] describes, and opens it.
     *
     * @param text the path and query of the link, starting with `/`; it may come from an attacker.
     * @param target where to show the link.
     * @return how it ended; [LinkResult.Rejected] when the text is refused.
     * @since 1.0.0
     */
    public suspend fun open(text: String, target: LinkTarget = LinkTarget.Focused): LinkResult

    /**
     * Opens [link].
     *
     * @param link the link.
     * @param target where to show the link.
     * @return how it ended.
     * @since 1.0.0
     */
    public suspend fun open(link: RouteLink, target: LinkTarget = LinkTarget.Focused): LinkResult

    /**
     * Writes the link of the top page of [window]; while a reactive redirect shows its route, the link of the page it
     * covers.
     *
     * @param window the window.
     * @return the link; `null` when the window is not open, shows no page or its route has no link.
     * @since 1.0.0
     */
    public fun linkOf(window: WindowHandle): RouteLink?
}
