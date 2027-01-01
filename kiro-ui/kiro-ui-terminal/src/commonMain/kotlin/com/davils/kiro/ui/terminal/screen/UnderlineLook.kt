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

package com.davils.kiro.ui.terminal.screen

/**
 * The line under the cells of a [ScreenRun].
 *
 * @since 1.0.0
 */
public enum class UnderlineLook {
    /**
     * One straight line.
     *
     * @since 1.0.0
     */
    Straight,

    /**
     * Two straight lines.
     *
     * @since 1.0.0
     */
    Double,

    /**
     * A wave, which often marks a mistake.
     *
     * @since 1.0.0
     */
    Curly,

    /**
     * A line of dots.
     *
     * @since 1.0.0
     */
    Dotted,

    /**
     * A line of dashes.
     *
     * @since 1.0.0
     */
    Dashed,
}
