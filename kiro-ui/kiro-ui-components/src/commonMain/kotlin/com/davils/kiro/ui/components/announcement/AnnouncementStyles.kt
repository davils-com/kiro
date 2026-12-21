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

package com.davils.kiro.ui.components.announcement

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [AnnouncementStyle] of an [Announcement] for a theme.
 *
 * Register your own under [AnnouncementStyleKey] in the component styles of a theme to change every announcement.
 *
 * @since 1.0.0
 */
public fun interface AnnouncementStyles {
    /**
     * Returns the style of an announcement.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant, which decides the colors.
     * @return the style of an announcement.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: AnnouncementVariant): AnnouncementStyle

    /**
     * Holds the default announcement styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default announcement styles: a pill of the height of a control with a tag in the accent color, whose
         * hover and pressed colors come from the fill roles.
         *
         * @since 1.0.0
         */
        public val Default: AnnouncementStyles = AnnouncementStyles(::defaultAnnouncementStyle)
    }
}

/**
 * The key of the announcement styles in the component styles of a theme, named `announcement`.
 *
 * @since 1.0.0
 */
public val AnnouncementStyleKey: StyleKey<AnnouncementStyles> = StyleKey(
    name = "announcement",
) { _ -> AnnouncementStyles.Default }

/**
 * Returns the announcement style of the current theme.
 *
 * @param variant the variant, which decides the colors.
 * @return the style that the [AnnouncementStyles] registered under [AnnouncementStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun announcementStyle(variant: AnnouncementVariant): AnnouncementStyle =
    AnnouncementStyleKey.current.resolve(theme, variant)
