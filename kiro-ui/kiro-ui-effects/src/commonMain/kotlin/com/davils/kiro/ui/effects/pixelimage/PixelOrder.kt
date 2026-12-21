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

package com.davils.kiro.ui.effects.pixelimage

/**
 * The order in which the blocks of a [PixelImage] appear.
 *
 * @since 1.0.0
 */
public enum class PixelOrder {
    /**
     * The blocks appear in a random order that follows from the seed of the style.
     *
     * @since 1.0.0
     */
    Random,

    /**
     * The blocks appear row by row from the top, each row from the start.
     *
     * @since 1.0.0
     */
    Rows,

    /**
     * The blocks appear column by column from the start, each column from the top.
     *
     * @since 1.0.0
     */
    Columns,
}
