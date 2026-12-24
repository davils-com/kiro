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

package com.davils.kiro.ui.media.videocaptions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [VideoCaptionsStyle] of the [VideoCaptions] for a theme.
 *
 * Register your own under [VideoCaptionsStyleKey] in the component styles of a theme to change all captions.
 *
 * @since 1.0.0
 */
public fun interface VideoCaptionsStyles {
    /**
     * Returns the style of captions.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of captions.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): VideoCaptionsStyle

    /**
     * Holds the default styles of captions.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of captions: the text of the theme on an overlay surface, a twentieth of the video high.
         *
         * @since 1.0.0
         */
        public val Default: VideoCaptionsStyles = VideoCaptionsStyles(::defaultVideoCaptionsStyle)
    }
}

/**
 * The key of the captions styles in the component styles of a theme, named `videoCaptions`.
 *
 * @since 1.0.0
 */
public val VideoCaptionsStyleKey: StyleKey<VideoCaptionsStyles> = StyleKey(
    name = "videoCaptions",
) { _ -> VideoCaptionsStyles.Default }

/**
 * Returns the captions style of the current theme.
 *
 * @return the style that the [VideoCaptionsStyles] registered under [VideoCaptionsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun videoCaptionsStyle(): VideoCaptionsStyle = VideoCaptionsStyleKey.current.resolve(theme)
