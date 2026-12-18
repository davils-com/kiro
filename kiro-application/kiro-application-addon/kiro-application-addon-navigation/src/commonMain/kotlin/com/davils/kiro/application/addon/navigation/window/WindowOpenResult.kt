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

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.NavigationResult

/**
 * How [WindowRouter.open] ended. Its `toString` shows ids, codes and results, never a route or a link.
 *
 * @since 1.0.0
 */
public sealed interface WindowOpenResult {
    /**
     * Whether a window of the kind shows the route now, in the application or outside it.
     *
     * @since 1.0.0
     */
    public val isSuccess: Boolean get() = false

    /**
     * A new window was opened.
     *
     * @property window the window.
     * @since 1.0.0
     */
    public class Opened internal constructor(public val window: WindowHandle) : WindowOpenResult {
        override val isSuccess: Boolean get() = true

        /**
         * Shows the kind and the id of the window.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Opened(${window.kind.id}, ${window.id})"
    }

    /**
     * The kind allows a single window, which was open already: it was focused and navigated to the route.
     *
     * @property window the window.
     * @property navigation how the navigation to the route ended; `null` when no route was given.
     * @since 1.0.0
     */
    public class Focused internal constructor(
        public val window: WindowHandle,
        public val navigation: NavigationResult?,
    ) : WindowOpenResult {
        override val isSuccess: Boolean get() = navigation?.isSuccess ?: true

        /**
         * Shows the kind and the id of the window and the result of the navigation.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Focused(${window.kind.id}, ${window.id}, ${navigation ?: "none"})"
    }

    /**
     * The window was denied: its kind is unknown to the navigation, or an interceptor of the pipeline of the windows
     * denied it.
     *
     * @property denial why.
     * @since 1.0.0
     */
    public class Denied internal constructor(public val denial: Denial) : WindowOpenResult {
        /**
         * Compares the denial.
         *
         * @param other the object to compare with.
         * @return whether [other] is a denial with the same code.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Denied && other.denial == denial

        /**
         * Hashes the denial.
         *
         * @return the hash code.
         * @since 1.0.0
         */
        override fun hashCode(): Int = denial.hashCode()

        /**
         * Shows the code of the denial.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Denied(${denial.code})"
    }

    /**
     * The back stack of the window could not be opened, so no window was: a route guard denied it, its destination
     * is not one of the kind, its controller failed, or the pipeline failed or timed out.
     *
     * @property navigation how the navigation ended.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val navigation: NavigationResult) : WindowOpenResult {
        /**
         * Shows the result of the navigation.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Refused($navigation)"
    }

    /**
     * The platform shows one window only, one is open, and the platform could not open the route outside the
     * application.
     *
     * @since 1.0.0
     */
    public object Unsupported : WindowOpenResult {
        /**
         * Names the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Unsupported"
    }

    /**
     * The platform shows one window only and opened the route outside the application, such as in a new browser
     * tab.
     *
     * @property link the deep link that was opened.
     * @since 1.0.0
     */
    public class External internal constructor(public val link: RouteLink) : WindowOpenResult {
        override val isSuccess: Boolean get() = true

        /**
         * Names the result without the link.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "External"
    }

    /**
     * [com.davils.kiro.application.addon.navigation.Limits.MAX_WINDOWS] windows are open already.
     *
     * @since 1.0.0
     */
    public object LimitReached : WindowOpenResult {
        /**
         * Names the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "LimitReached"
    }
}
