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

package com.davils.kiro.ui.effects.ticker

/**
 * Where the price of a [Ticker] went, which decides its color, its icon and what it says.
 *
 * @since 1.0.0
 */
public enum class TickerTrend {
    /**
     * The price rose.
     *
     * @since 1.0.0
     */
    Rising,

    /**
     * The price fell.
     *
     * @since 1.0.0
     */
    Falling,

    /**
     * The price did not change.
     *
     * @since 1.0.0
     */
    Steady,
}

internal fun trendOf(change: Double): TickerTrend {
    if (change > 0.0) return TickerTrend.Rising
    return TickerTrend.Falling.takeIf { change < 0.0 } ?: TickerTrend.Steady
}
