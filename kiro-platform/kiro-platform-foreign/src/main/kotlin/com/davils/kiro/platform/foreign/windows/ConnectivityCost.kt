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
 * What the network costs, as `NL_NETWORK_CONNECTIVITY_COST_HINT` of `nldef.h` numbers it.
 *
 * @property code the number of the cost.
 * @since 1.0.0
 */
@DavilsInternal
public enum class ConnectivityCost(public val code: Int) {
    /**
     * Windows does not know, or named a cost this version does not know.
     *
     * @since 1.0.0
     */
    Unknown(code = 0),

    /**
     * Without a limit.
     *
     * @since 1.0.0
     */
    Unrestricted(code = 1),

    /**
     * A fixed amount of data.
     *
     * @since 1.0.0
     */
    Fixed(code = 2),

    /**
     * Paid by the amount of data.
     *
     * @since 1.0.0
     */
    Variable(code = 3),
    ;

    /**
     * Finds costs by their number.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Finds the cost of a number.
         *
         * @param code the number.
         * @return the cost, or [Unknown] for a number this version does not know.
         * @since 1.0.0
         */
        public fun of(code: Int): ConnectivityCost = entries.firstOrNull { cost -> cost.code == code } ?: Unknown
    }
}
