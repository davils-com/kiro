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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ActionBarStyle] of an [ActionBar] for a theme.
 *
 * Register your own under [ActionBarStyleKey] in the component styles of a theme to change every action bar.
 *
 * @since 1.0.0
 */
public fun interface ActionBarStyles {
    /**
     * Returns the style of an action bar.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an action bar.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ActionBarStyle

    /**
     * Holds the default action bar styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default action bar styles: a rounded overlay surface with a fine border and a soft shadow, a ghost close
         * button, texts in the language of the theme and the overlay motion.
         *
         * @since 1.0.0
         */
        public val Default: ActionBarStyles = ActionBarStyles(::defaultActionBarStyle)
    }
}

/**
 * The key of the action bar styles in the component styles of a theme, named `action-bar`.
 *
 * @since 1.0.0
 */
public val ActionBarStyleKey: StyleKey<ActionBarStyles> = StyleKey(name = "action-bar") { _ -> ActionBarStyles.Default }

/**
 * Returns the action bar style of the current theme.
 *
 * @return the style that the [ActionBarStyles] registered under [ActionBarStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun actionBarStyle(): ActionBarStyle = ActionBarStyleKey.current.resolve(theme)
