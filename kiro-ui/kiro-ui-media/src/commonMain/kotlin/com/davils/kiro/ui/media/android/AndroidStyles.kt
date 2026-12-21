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

package com.davils.kiro.ui.media.android

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [AndroidStyle] of an [Android] for a theme.
 *
 * Register your own under [AndroidStyleKey] in the component styles of a theme to change every Android frame.
 *
 * @since 1.0.0
 */
public fun interface AndroidStyles {
    /**
     * Returns the style of an Android frame.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an Android frame.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AndroidStyle

    /**
     * Holds the default Android frame styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default Android frame styles: a sunken body with a hairline border, a round camera hole, two side buttons
         * and a status bar with the signal, the network and the battery, in the neutral colors of the theme.
         *
         * @since 1.0.0
         */
        public val Default: AndroidStyles = AndroidStyles(::defaultAndroidStyle)
    }
}

/**
 * The key of the Android frame styles in the component styles of a theme, named `android`.
 *
 * @since 1.0.0
 */
public val AndroidStyleKey: StyleKey<AndroidStyles> = StyleKey(name = "android") { _ -> AndroidStyles.Default }

/**
 * Returns the Android frame style of the current theme.
 *
 * @return the style that the [AndroidStyles] registered under [AndroidStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun androidStyle(): AndroidStyle = AndroidStyleKey.current.resolve(theme)
