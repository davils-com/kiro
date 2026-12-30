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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names

/**
 * Why a request was denied: a dotted code in lower case of at most [Limits.MAX_NAME_LENGTH] characters, such as
 * `servers.locked`. The codes of the engine start with `navigation.`.
 *
 * Immutable; compared by its code, which is shown by `toString` and must never hold a secret.
 *
 * @property code the code.
 * @throws IllegalArgumentException if [code] is no dotted name in lower case within the limit.
 * @since 1.0.0
 */
public class Denial(public val code: String) {
    init {
        val _ = Names.CODE.requireValid(text = code, kind = "denial code")
    }

    /**
     * Compares the codes.
     *
     * @param other the object to compare with.
     * @return whether [other] is a denial with the same code.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is Denial && other.code == code

    /**
     * Hashes the code.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = code.hashCode()

    /**
     * Shows the code.
     *
     * @return the denial as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Denial($code)"

    /**
     * The denials of the engine.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A redirect followed more than [Limits.MAX_REDIRECTS] redirects.
         *
         * @since 1.0.0
         */
        public val TOO_MANY_REDIRECTS: Denial = Denial("navigation.too-many-redirects")

        /**
         * The workspace holds [Limits.MAX_VIEWS] tabs already.
         *
         * @since 1.0.0
         */
        public val WORKSPACE_FULL: Denial = Denial("navigation.workspace-full")

        /**
         * One more window of a workspace would exceed [Limits.MAX_WINDOWS].
         *
         * @since 1.0.0
         */
        public val TOO_MANY_WINDOWS: Denial = Denial("navigation.too-many-windows")

        /**
         * The stack would hold more than [Limits.MAX_STACK_DEPTH] entries.
         *
         * @since 1.0.0
         */
        public val STACK_FULL: Denial = Denial("navigation.stack-full")

        /**
         * The first entry of a stack would be a dialog or a sheet instead of a page.
         *
         * @since 1.0.0
         */
        public val NOT_A_PAGE: Denial = Denial("navigation.not-a-page")

        /**
         * The current principal lacks a role the destination requires, or there is no principal.
         *
         * @since 1.0.0
         */
        public val ROLE_REQUIRED: Denial = Denial("navigation.role-required")

        /**
         * The kind of a window is unknown to the navigation, or was withdrawn with the addon that contributed it.
         *
         * @since 1.0.0
         */
        public val UNKNOWN_WINDOW: Denial = Denial("navigation.unknown-window")

        /**
         * A reactive redirect holds the router: while its condition is true, only its destination and the
         * destinations it allows may be shown.
         *
         * @since 1.0.0
         */
        public val CONDITION_ACTIVE: Denial = Denial("navigation.condition-active")

        /**
         * An interceptor of a pipeline of the navigation ended the run without a denial of its own.
         *
         * @since 1.0.0
         */
        public val INTERCEPTED: Denial = Denial("navigation.intercepted")
    }
}
