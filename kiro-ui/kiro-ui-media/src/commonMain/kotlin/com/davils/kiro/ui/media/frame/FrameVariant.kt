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

package com.davils.kiro.ui.media.frame

/**
 * How a [Frame] holds its parts.
 *
 * @since 1.0.0
 */
public interface FrameVariant {
    /**
     * A sunken frame around raised panels that stand apart.
     *
     * @since 1.0.0
     */
    public data object Default : FrameVariant

    /**
     * Parts that touch, joined by hairlines, as in a window with a title and a status bar.
     *
     * @since 1.0.0
     */
    public data object Stacked : FrameVariant
}
