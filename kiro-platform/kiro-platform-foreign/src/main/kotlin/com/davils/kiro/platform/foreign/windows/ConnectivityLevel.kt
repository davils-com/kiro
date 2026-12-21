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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * How far the network reaches, as `NL_NETWORK_CONNECTIVITY_LEVEL_HINT` of `nldef.h` numbers it.
 *
 * @property code the number of the level.
 * @since 1.0.0
 */
@DavilsInternal
public enum class ConnectivityLevel(public val code: Int) {
    /**
     * Windows does not know, or named a level this version does not know.
     *
     * @since 1.0.0
     */
    Unknown(code = 0),

    /**
     * No network.
     *
     * @since 1.0.0
     */
    None(code = 1),

    /**
     * Only the local network.
     *
     * @since 1.0.0
     */
    LocalAccess(code = 2),

    /**
     * The internet.
     *
     * @since 1.0.0
     */
    InternetAccess(code = 3),

    /**
     * The internet behind a portal, such as in a hotel.
     *
     * @since 1.0.0
     */
    ConstrainedInternetAccess(code = 4),

    /**
     * A network that is hidden from the user.
     *
     * @since 1.0.0
     */
    Hidden(code = 5),
    ;

    /**
     * Finds levels by their number.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Finds the level of a number.
         *
         * @param code the number.
         * @return the level, or [Unknown] for a number this version does not know.
         * @since 1.0.0
         */
        public fun of(code: Int): ConnectivityLevel = entries.firstOrNull { level -> level.code == code } ?: Unknown
    }
}
