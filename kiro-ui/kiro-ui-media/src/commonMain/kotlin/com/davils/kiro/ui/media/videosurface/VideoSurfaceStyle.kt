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

package com.davils.kiro.ui.media.videosurface

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale

/**
 * The look of a [VideoSurface].
 *
 * @property container the color behind the video where it does not fill the surface.
 * @property scale how the video fills the surface.
 * @since 1.0.0
 */
@Immutable
public class VideoSurfaceStyle(public val container: Color, public val scale: ContentScale) {
    /**
     * Returns a copy of this [VideoSurfaceStyle] with the given values replaced and every other value kept.
     *
     * @param container the new value of [container].
     * @param scale the new value of [scale].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(container: Color = this.container, scale: ContentScale = this.scale): VideoSurfaceStyle =
        VideoSurfaceStyle(container = container, scale = scale)

    override fun equals(other: Any?): Boolean = other is VideoSurfaceStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoSurfaceStyle(container=$container, scale=$scale)"

    private fun values(): List<Any?> = listOf(container, scale)
}
