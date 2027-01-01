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

package com.davils.kiro.platform.terminal.picture

/**
 * Where a picture lies between the cells.
 *
 * @since 1.0.0
 */
public enum class PictureLayer {
    /**
     * Under the colors of the cells, so it shows only where a cell has the usual background.
     *
     * @since 1.0.0
     */
    BelowBackground,

    /**
     * Over the colors of the cells and under the text.
     *
     * @since 1.0.0
     */
    BelowText,

    /**
     * Over the text.
     *
     * @since 1.0.0
     */
    AboveText,
}
