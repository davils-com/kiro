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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.tabs.TabsStyleKey
import com.davils.kiro.ui.components.tabs.TabsVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SectionTabsStyle] of [SectionTabs] for a theme.
 *
 * Register your own under [SectionTabsStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface SectionTabsStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SectionTabsStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the default tabs of the theme, two steps of spacing above the outlet.
         *
         * @since 1.0.0
         */
        public val Default: SectionTabsStyles = SectionTabsStyles(::defaultSectionTabsStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @return the style that the [SectionTabsStyles] registered under [SectionTabsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sectionTabsStyle(): SectionTabsStyle = SectionTabsStyleKey.current.resolve(Theme.current)

internal fun defaultSectionTabsStyle(theme: Theme): SectionTabsStyle {
    val tabs = theme.components.resolve(key = TabsStyleKey, theme = theme)
    return SectionTabsStyle(tabs = tabs.resolve(theme = theme, variant = TabsVariant.Default), gap = theme.spacing(2f))
}

/**
 * The key of the styles in the component styles of a theme, named `section-tabs`.
 *
 * @since 1.0.0
 */
public val SectionTabsStyleKey: StyleKey<SectionTabsStyles> = StyleKey(
    name = "section-tabs",
) { _ -> SectionTabsStyles.Default }
