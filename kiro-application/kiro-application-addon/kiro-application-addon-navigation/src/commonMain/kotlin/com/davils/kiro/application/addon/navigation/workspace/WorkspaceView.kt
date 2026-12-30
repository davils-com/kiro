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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.StateFlow

/**
 * One view of a [Workspace]: a tab or a tool window with pages and a history of its own, wherever it lies.
 *
 * @since 1.0.0
 */
public interface WorkspaceView {
    /**
     * The id under which the layout names it: the id of its destination for a tool window, a number after a `#` for a
     * page.
     *
     * @since 1.0.0
     */
    public val id: String

    /**
     * The title of the page it shows, or the one it had last while its pages are not open.
     *
     * @since 1.0.0
     */
    public val title: StateFlow<Message>

    /**
     * What it can show now.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<WorkspaceViewState>

    /**
     * The description of a tool window; `null` for a page, and for a tool window whose destination is missing.
     *
     * @since 1.0.0
     */
    public val tool: Tool<*>?

    /**
     * The links of its pages, the bottom first; what they were last while its pages are not open. Empty for a tool
     * window that was never open.
     *
     * @since 1.0.0
     */
    public val links: List<RouteLink>
}
