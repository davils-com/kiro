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

package com.davils.kiro.ui.components.floating

/**
 * Where a [Floating] pins its element to its content: at a corner, at the middle of an edge or at the center.
 *
 * Start and end follow the direction of the text.
 *
 * @since 1.0.0
 */
public enum class FloatPlacement(internal val horizontal: Int, internal val vertical: Int) {
    /**
     * The corner at the top and the start.
     *
     * @since 1.0.0
     */
    TopStart(horizontal = -1, vertical = -1),

    /**
     * The middle of the top edge.
     *
     * @since 1.0.0
     */
    TopCenter(horizontal = 0, vertical = -1),

    /**
     * The corner at the top and the end.
     *
     * @since 1.0.0
     */
    TopEnd(horizontal = 1, vertical = -1),

    /**
     * The middle of the start edge.
     *
     * @since 1.0.0
     */
    CenterStart(horizontal = -1, vertical = 0),

    /**
     * The center of the content.
     *
     * @since 1.0.0
     */
    Center(horizontal = 0, vertical = 0),

    /**
     * The middle of the end edge.
     *
     * @since 1.0.0
     */
    CenterEnd(horizontal = 1, vertical = 0),

    /**
     * The corner at the bottom and the start.
     *
     * @since 1.0.0
     */
    BottomStart(horizontal = -1, vertical = 1),

    /**
     * The middle of the bottom edge.
     *
     * @since 1.0.0
     */
    BottomCenter(horizontal = 0, vertical = 1),

    /**
     * The corner at the bottom and the end.
     *
     * @since 1.0.0
     */
    BottomEnd(horizontal = 1, vertical = 1),
}
