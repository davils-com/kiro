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

import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.workspace.internal.LiveView

/**
 * What a [WorkspaceView] can show now.
 *
 * @since 1.0.0
 */
public sealed interface WorkspaceViewState {
    /**
     * Its pages are not open yet. The view of a restored workspace opens them when it is shown the first time.
     *
     * @since 1.0.0
     */
    public class Waiting internal constructor(internal val live: LiveView? = null) : WorkspaceViewState {
        override fun toString(): String = "Waiting(isOpening=${live != null})"
    }

    /**
     * Its pages are open.
     *
     * @since 1.0.0
     */
    public class Open internal constructor(internal val live: LiveView) : WorkspaceViewState {
        /**
         * The pages of the view, with a history of their own.
         *
         * @since 1.0.0
         */
        public val pages: PageRouter get() = live.router

        override fun toString(): String = "Open"
    }

    /**
     * No destination shows its link, such as one of a plugin that is not loaded. It opens by itself once there is one.
     *
     * @since 1.0.0
     */
    public object Missing : WorkspaceViewState {
        override fun toString(): String = "Missing"
    }

    /**
     * A guard, a role or a failure kept its pages from opening.
     *
     * @property result why.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val result: NavigationResult) : WorkspaceViewState {
        override fun toString(): String = "Refused($result)"
    }

    /**
     * Drawing it failed, reported with [Workspace.fail]. Its pages stay open behind it.
     *
     * @since 1.0.0
     */
    public class Failed internal constructor(internal val live: LiveView) : WorkspaceViewState {
        override fun toString(): String = "Failed"
    }

    /**
     * It was closed and does not come back.
     *
     * @since 1.0.0
     */
    public object Closed : WorkspaceViewState {
        override fun toString(): String = "Closed"
    }
}
