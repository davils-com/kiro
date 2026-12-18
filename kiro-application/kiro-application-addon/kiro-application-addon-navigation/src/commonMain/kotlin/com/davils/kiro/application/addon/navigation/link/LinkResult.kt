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

import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult

/**
 * How [Links.open] ended.
 *
 * @since 1.0.0
 */
public sealed interface LinkResult {
    /**
     * Whether the link is shown now.
     *
     * @since 1.0.0
     */
    public val isSuccess: Boolean

    /**
     * The link was refused before any other work.
     *
     * @property refusal why.
     * @since 1.0.0
     */
    public class Rejected(public val refusal: LinkRefusal) : LinkResult {
        override val isSuccess: Boolean get() = false

        /**
         * Shows the refusal.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Rejected($refusal)"
    }

    /**
     * No destination matches the link and there is no fallback, or no window kind may show it.
     *
     * @since 1.0.0
     */
    public object NotFound : LinkResult {
        override val isSuccess: Boolean get() = false

        /**
         * Shows the kind of the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "NotFound"
    }

    /**
     * The window of a [LinkTarget.Window] is not open.
     *
     * @since 1.0.0
     */
    public object NotOpen : LinkResult {
        override val isSuccess: Boolean get() = false

        /**
         * Shows the kind of the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "NotOpen"
    }

    /**
     * An open window navigated to the stack of the link.
     *
     * @property window the window.
     * @property navigation how its navigation ended.
     * @since 1.0.0
     */
    public class Navigated(public val window: WindowHandle, public val navigation: NavigationResult) : LinkResult {
        override val isSuccess: Boolean get() = navigation.isSuccess

        /**
         * Shows the window and the result of its navigation.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Navigated(${window.id}, $navigation)"
    }

    /**
     * A window was opened for the link, or the window of a kind with a single instance was focused.
     *
     * @property window how opening the window ended.
     * @since 1.0.0
     */
    public class Opened(public val window: WindowOpenResult) : LinkResult {
        override val isSuccess: Boolean get() = window.isSuccess

        /**
         * Shows how opening the window ended.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Opened($window)"
    }
}
