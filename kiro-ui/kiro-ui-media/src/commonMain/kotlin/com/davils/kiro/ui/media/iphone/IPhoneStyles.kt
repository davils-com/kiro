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

package com.davils.kiro.ui.media.iphone

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [IPhoneStyle] of an [IPhone] for a theme.
 *
 * Register your own under [IPhoneStyleKey] in the component styles of a theme to change every iPhone frame.
 *
 * @since 1.0.0
 */
public fun interface IPhoneStyles {
    /**
     * Returns the style of an iPhone frame.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an iPhone frame.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): IPhoneStyle

    /**
     * Holds the default iPhone frame styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default iPhone frame styles: a sunken body with a hairline border, a pill-shaped island and four side
         * buttons, in the neutral colors of the theme.
         *
         * @since 1.0.0
         */
        public val Default: IPhoneStyles = IPhoneStyles(::defaultIPhoneStyle)
    }
}

/**
 * The key of the iPhone frame styles in the component styles of a theme, named `iphone`.
 *
 * @since 1.0.0
 */
public val IPhoneStyleKey: StyleKey<IPhoneStyles> = StyleKey(name = "iphone") { _ -> IPhoneStyles.Default }

/**
 * Returns the iPhone frame style of the current theme.
 *
 * @return the style that the [IPhoneStyles] registered under [IPhoneStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun iPhoneStyle(): IPhoneStyle = IPhoneStyleKey.current.resolve(theme)
