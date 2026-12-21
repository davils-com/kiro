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

package com.davils.kiro.ui.effects.hello

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [HelloEffectStyle] of a [HelloEffect] for a theme.
 *
 * Register your own under [HelloEffectStyleKey] in the component styles of a theme to change every hello effect.
 *
 * @since 1.0.0
 */
public fun interface HelloEffectStyles {
    /**
     * Returns the style of a hello effect.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a hello effect.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): HelloEffectStyle

    /**
     * Holds the default hello effect styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default hello effect styles: a drawing twenty steps of the spacing high in the strong content color,
         * written in eight long durations at the speed of ambient motion, described in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: HelloEffectStyles = HelloEffectStyles(::defaultHelloEffectStyle)
    }
}

/**
 * The key of the hello effect styles in the component styles of a theme, named `helloEffect`.
 *
 * @since 1.0.0
 */
public val HelloEffectStyleKey: StyleKey<HelloEffectStyles> = StyleKey(
    name = "helloEffect",
) { _ -> HelloEffectStyles.Default }

/**
 * Returns the hello effect style of the current theme.
 *
 * @return the style that the [HelloEffectStyles] registered under [HelloEffectStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun helloEffectStyle(): HelloEffectStyle = HelloEffectStyleKey.current.resolve(theme)
