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

package com.davils.kiro.ui.media.comparison

/**
 * How the pointer moves the line of a [Comparison]. The keyboard and the actions of accessibility move it in every
 * mode.
 *
 * @since 1.0.0
 */
public enum class ComparisonMode {
    /**
     * The line follows a press or a drag.
     *
     * @since 1.0.0
     */
    Drag,

    /**
     * The line follows the pointer while it hovers the comparison, and a press or a drag as well.
     *
     * @since 1.0.0
     */
    Hover,
}
