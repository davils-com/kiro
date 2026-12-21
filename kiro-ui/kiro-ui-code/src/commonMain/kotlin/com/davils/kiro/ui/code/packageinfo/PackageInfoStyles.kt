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

package com.davils.kiro.ui.code.packageinfo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PackageInfoStyle] of a [PackageInfo] for a theme.
 *
 * Register your own under [PackageInfoStyleKey] in the component styles of a theme to change every package info.
 *
 * @since 1.0.0
 */
public fun interface PackageInfoStyles {
    /**
     * Returns the style of a package info.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a package info.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PackageInfoStyle

    /**
     * Holds the default package info styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default package info styles: a raised card with a hairline border, the name and the versions in the
         * monospaced font, a badge in the tone of the change and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: PackageInfoStyles = PackageInfoStyles(::defaultPackageInfoStyle)
    }
}

/**
 * The key of the package info styles in the component styles of a theme, named `package-info`.
 *
 * @since 1.0.0
 */
public val PackageInfoStyleKey: StyleKey<PackageInfoStyles> = StyleKey(
    name = "package-info",
) { _ -> PackageInfoStyles.Default }

/**
 * Returns the package info style of the current theme.
 *
 * @return the style that the [PackageInfoStyles] registered under [PackageInfoStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun packageInfoStyle(): PackageInfoStyle = PackageInfoStyleKey.current.resolve(theme)
