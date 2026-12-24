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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.layout.ContentScale
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [VideoSurfaceStyle] of a [VideoSurface] for a theme.
 *
 * Register your own under [VideoSurfaceStyleKey] in the component styles of a theme to change every video surface.
 *
 * @since 1.0.0
 */
public fun interface VideoSurfaceStyles {
    /**
     * Returns the style of a video surface.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a video surface.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): VideoSurfaceStyle

    /**
     * Holds the default video surface styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default video surface styles: the whole video, on the media color.
         *
         * @since 1.0.0
         */
        public val Default: VideoSurfaceStyles = VideoSurfaceStyles { theme ->
            VideoSurfaceStyle(container = theme.colors.media, scale = ContentScale.Fit)
        }
    }
}

/**
 * The key of the video surface styles in the component styles of a theme, named `videoSurface`.
 *
 * @since 1.0.0
 */
public val VideoSurfaceStyleKey: StyleKey<VideoSurfaceStyles> = StyleKey(
    name = "videoSurface",
) { _ -> VideoSurfaceStyles.Default }

/**
 * Returns the video surface style of the current theme.
 *
 * @return the style that the [VideoSurfaceStyles] registered under [VideoSurfaceStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun videoSurfaceStyle(): VideoSurfaceStyle = VideoSurfaceStyleKey.current.resolve(theme)
