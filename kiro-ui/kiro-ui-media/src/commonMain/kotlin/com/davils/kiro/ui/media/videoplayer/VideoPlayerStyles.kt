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

package com.davils.kiro.ui.media.videoplayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [VideoPlayerStyle] of a [VideoPlayer] for a theme.
 *
 * Register your own under [VideoPlayerStyleKey] in the component styles of a theme to change every video player.
 *
 * @since 1.0.0
 */
public fun interface VideoPlayerStyles {
    /**
     * Returns the style of a video player.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a video player.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): VideoPlayerStyle

    /**
     * Holds the default video player styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default video player styles: the video on the sunken surface with a hairline border, a raised row of
         * ghost buttons and sliders below it, Lucide icons and lengths from the spacing.
         *
         * @since 1.0.0
         */
        public val Default: VideoPlayerStyles = VideoPlayerStyles(::defaultVideoPlayerStyle)
    }
}

/**
 * The key of the video player styles in the component styles of a theme, named `videoPlayer`.
 *
 * @since 1.0.0
 */
public val VideoPlayerStyleKey: StyleKey<VideoPlayerStyles> = StyleKey(
    name = "videoPlayer",
) { _ -> VideoPlayerStyles.Default }

/**
 * Returns the video player style of the current theme.
 *
 * @return the style that the [VideoPlayerStyles] registered under [VideoPlayerStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun videoPlayerStyle(): VideoPlayerStyle = VideoPlayerStyleKey.current.resolve(theme)
