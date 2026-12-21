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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Whether a path of the network can be used, as `nw_path_status_t` of `Network/path.h` numbers it.
 *
 * @property code the number of the status.
 * @since 1.0.0
 */
@DavilsInternal
public enum class PathStatus(public val code: Int) {
    /**
     * `nw_path_status_invalid`: the path is not valid.
     *
     * @since 1.0.0
     */
    Invalid(code = 0),

    /**
     * `nw_path_status_satisfied`: the path can be used.
     *
     * @since 1.0.0
     */
    Satisfied(code = 1),

    /**
     * `nw_path_status_unsatisfied`: the path cannot be used.
     *
     * @since 1.0.0
     */
    Unsatisfied(code = 2),

    /**
     * `nw_path_status_satisfiable`: the path is not up, but a connection would bring it up.
     *
     * @since 1.0.0
     */
    Satisfiable(code = 3),
    ;

    /**
     * Finds statuses by their number.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Finds the status of a number.
         *
         * @param code the number.
         * @return the status, or [Invalid] for a number this version does not know.
         * @since 1.0.0
         */
        public fun of(code: Int): PathStatus = entries.firstOrNull { status -> status.code == code } ?: Invalid
    }
}
