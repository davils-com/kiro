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

package com.davils.kiro.ui.components.limelightnav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [LimelightNavStyle] of a [LimelightNav] for a theme.
 *
 * Register your own under [LimelightNavStyleKey] in the component styles of a theme to change every limelight
 * navigation.
 *
 * @since 1.0.0
 */
public fun interface LimelightNavStyles {
    /**
     * Returns the style of a limelight navigation.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a limelight navigation.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): LimelightNavStyle

    /**
     * Holds the default limelight navigation styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default limelight navigation styles: a flat bar with a fine border whose items are quiet until they are
         * chosen, and a short bar in the accent color that glides along the top edge with the indicator motion.
         *
         * @since 1.0.0
         */
        public val Default: LimelightNavStyles = LimelightNavStyles(::defaultLimelightNavStyle)
    }
}

/**
 * The key of the limelight navigation styles in the component styles of a theme, named `limelight-nav`.
 *
 * @since 1.0.0
 */
public val LimelightNavStyleKey: StyleKey<LimelightNavStyles> = StyleKey(
    name = "limelight-nav",
) { _ -> LimelightNavStyles.Default }

/**
 * Returns the limelight navigation style of the current theme.
 *
 * @return the style that the [LimelightNavStyles] registered under [LimelightNavStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun limelightNavStyle(): LimelightNavStyle = LimelightNavStyleKey.current.resolve(theme)
