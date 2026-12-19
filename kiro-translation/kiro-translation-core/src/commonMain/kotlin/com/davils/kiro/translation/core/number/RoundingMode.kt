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

package com.davils.kiro.translation.core.number

/**
 * How a number is rounded to the digits it is shown with.
 *
 * @since 1.0.0
 */
public enum class RoundingMode {
    /**
     * Towards positive infinity.
     *
     * @since 1.0.0
     */
    Ceil,

    /**
     * Towards negative infinity.
     *
     * @since 1.0.0
     */
    Floor,

    /**
     * Away from zero.
     *
     * @since 1.0.0
     */
    Expand,

    /**
     * Towards zero.
     *
     * @since 1.0.0
     */
    Trunc,

    /**
     * To the nearest, a half towards positive infinity.
     *
     * @since 1.0.0
     */
    HalfCeil,

    /**
     * To the nearest, a half towards negative infinity.
     *
     * @since 1.0.0
     */
    HalfFloor,

    /**
     * To the nearest, a half away from zero.
     *
     * @since 1.0.0
     */
    HalfExpand,

    /**
     * To the nearest, a half towards zero.
     *
     * @since 1.0.0
     */
    HalfTrunc,

    /**
     * To the nearest, a half to the even neighbour.
     *
     * @since 1.0.0
     */
    HalfEven,
}
