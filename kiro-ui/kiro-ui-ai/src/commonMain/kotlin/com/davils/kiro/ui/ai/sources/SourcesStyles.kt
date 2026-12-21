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

package com.davils.kiro.ui.ai.sources

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SourcesStyle] of a [Sources] for a theme.
 *
 * Register your own under [SourcesStyleKey] in the component styles of a theme to change every list of sources.
 *
 * @since 1.0.0
 */
public fun interface SourcesStyles {
    /**
     * Returns the style of a list of sources.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a list of sources.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SourcesStyle

    /**
     * Holds the default list of sources styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of sources: a quiet header with a book, links in the accent color that are underlined on
         * hover, sized from the controls of the theme and named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: SourcesStyles = SourcesStyles(::defaultSourcesStyle)
    }
}

/**
 * The key of the list of sources styles in the component styles of a theme, named `sources`.
 *
 * @since 1.0.0
 */
public val SourcesStyleKey: StyleKey<SourcesStyles> = StyleKey(name = "sources") { _ -> SourcesStyles.Default }

/**
 * Returns the list of sources style of the current theme.
 *
 * @return the style that the [SourcesStyles] registered under [SourcesStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sourcesStyle(): SourcesStyle = SourcesStyleKey.current.resolve(theme)
