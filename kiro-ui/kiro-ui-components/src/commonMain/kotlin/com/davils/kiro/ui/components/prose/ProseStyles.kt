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

package com.davils.kiro.ui.components.prose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ProseStyle] of a [Prose] for a theme.
 *
 * Register your own under [ProseStyleKey] in the component styles of a theme to change every prose.
 *
 * @since 1.0.0
 */
public fun interface ProseStyles {
    /**
     * Returns the style of a prose.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a prose.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ProseStyle

    /**
     * Holds the default prose styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default prose styles: headings from the type scale in the heading family, running text of the base size
         * with a relaxed line height, and distances in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: ProseStyles = ProseStyles(::defaultProseStyle)
    }
}

/**
 * The key of the prose styles in the component styles of a theme, named `prose`.
 *
 * @since 1.0.0
 */
public val ProseStyleKey: StyleKey<ProseStyles> = StyleKey(name = "prose") { _ -> ProseStyles.Default }

/**
 * Returns the prose style of the current theme.
 *
 * @return the style that the [ProseStyles] registered under [ProseStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun proseStyle(): ProseStyle = ProseStyleKey.current.resolve(theme)
