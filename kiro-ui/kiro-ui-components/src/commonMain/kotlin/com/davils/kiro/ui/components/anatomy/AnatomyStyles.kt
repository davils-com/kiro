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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [AnatomyStyle] of an [Anatomy] for a theme.
 *
 * Register your own under [AnatomyStyleKey] in the component styles of a theme to change every anatomy.
 *
 * @since 1.0.0
 */
public fun interface AnatomyStyles {
    /**
     * Returns the style of an anatomy.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant, which decides how the lines run.
     * @return the style of an anatomy.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: AnatomyVariant): AnatomyStyle

    /**
     * Holds the default anatomy styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default anatomy styles: numbered markers in the accent color, small labels and hairlines in the strong
         * stroke color.
         *
         * @since 1.0.0
         */
        public val Default: AnatomyStyles = AnatomyStyles(::defaultAnatomyStyle)
    }
}

/**
 * The key of the anatomy styles in the component styles of a theme, named `anatomy`.
 *
 * @since 1.0.0
 */
public val AnatomyStyleKey: StyleKey<AnatomyStyles> = StyleKey(name = "anatomy") { _ -> AnatomyStyles.Default }

/**
 * Returns the anatomy style of the current theme.
 *
 * @param variant the variant, which decides how the lines run.
 * @return the style that the [AnatomyStyles] registered under [AnatomyStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun anatomyStyle(variant: AnatomyVariant): AnatomyStyle = AnatomyStyleKey.current.resolve(theme, variant)
