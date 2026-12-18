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

package com.davils.kiro.application.addon.navigation.guard

import com.davils.kiro.application.addon.navigation.route.Route

/**
 * The decision of a [RouteGuard].
 *
 * @since 1.0.0
 */
public sealed interface GuardDecision {
    /**
     * The route may be opened, unless another guard decides otherwise.
     *
     * @since 1.0.0
     */
    public object Allow : GuardDecision {
        /**
         * Names the decision.
         *
         * @return `Allow`.
         * @since 1.0.0
         */
        override fun toString(): String = "Allow"
    }

    /**
     * The route is denied, and the request ends with `Denied` and [denial].
     *
     * @property denial why the route is denied.
     * @since 1.0.0
     */
    public class Deny(public val denial: Denial) : GuardDecision {
        /**
         * Shows the code of the denial.
         *
         * @return the decision as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Deny(${denial.code})"
    }

    /**
     * [route] is opened instead, with the guards of its destination asked again. A request follows at most
     * `Limits.MAX_REDIRECTS` redirects and is denied with [Denial.TOO_MANY_REDIRECTS] after that.
     *
     * @property route the route to open instead; a route without a destination ends the request with `NotFound`.
     * @since 1.0.0
     */
    public class Redirect(public val route: Route) : GuardDecision {
        /**
         * Shows the class of the route, never its values.
         *
         * @return the decision as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Redirect(${route::class.simpleName.orEmpty()})"
    }
}
