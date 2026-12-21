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

package com.davils.kiro.ui.components.dial

/**
 * The size of an [AngleSlider] and a [CircularSlider].
 *
 * The sizes are open: implement this interface for a size of your own and resolve it in your [AngleSliderStyles] and
 * [CircularSliderStyles].
 *
 * @since 1.0.0
 */
public interface DialSize {
    /**
     * The size of a dial that stands beside a few fields.
     *
     * @since 1.0.0
     */
    public data object Default : DialSize

    /**
     * A smaller dial, for toolbars and dense panels.
     *
     * @since 1.0.0
     */
    public data object Sm : DialSize

    /**
     * A larger dial, for a value that stands alone.
     *
     * @since 1.0.0
     */
    public data object Lg : DialSize
}
