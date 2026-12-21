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
 * What Windows tells about the network, `NL_NETWORK_CONNECTIVITY_HINT`.
 *
 * @property level how far the network reaches.
 * @property cost what it costs.
 * @property isApproachingDataLimit whether the limit of data is near.
 * @property isOverDataLimit whether the limit of data is passed.
 * @property isRoaming whether the network roams.
 * @constructor Holds the hint.
 * @since 1.0.0
 */
@DavilsInternal
public class NetworkHint(
    public val level: ConnectivityLevel,
    public val cost: ConnectivityCost,
    public val isApproachingDataLimit: Boolean,
    public val isOverDataLimit: Boolean,
    public val isRoaming: Boolean,
) {
    /**
     * Compares every value.
     *
     * @param other the other hint.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is NetworkHint && other.toString() == toString()

    /**
     * Hashes every value.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = toString().hashCode()

    /**
     * Shows every value.
     *
     * @return the hint as text.
     * @since 1.0.0
     */
    override fun toString(): String = "NetworkHint(level=$level, cost=$cost, " +
        "isApproachingDataLimit=$isApproachingDataLimit, isOverDataLimit=$isOverDataLimit, isRoaming=$isRoaming)"
}
