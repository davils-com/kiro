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

package com.davils.kiro.application.addon.shortcut.overview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.application.addon.shortcut.texts.ShortcutTexts
import com.davils.kiro.ui.components.dialog.DialogStyleKey
import com.davils.kiro.ui.components.input.InputStyleKey
import com.davils.kiro.ui.components.kbd.KbdStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val GAP_STEPS: Float = 4f

private const val HEIGHT_STEPS: Float = 96f

/**
 * Resolves the [ShortcutOverviewStyle] of a [ShortcutOverview] for a theme.
 *
 * Register your own under [ShortcutOverviewStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface ShortcutOverviewStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ShortcutOverviewStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the dialog, the search field and the keys of the theme, with English texts.
         *
         * @since 1.0.0
         */
        public val Default: ShortcutOverviewStyles = ShortcutOverviewStyles(::defaultShortcutOverviewStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @return the style that the [ShortcutOverviewStyles] registered under [ShortcutOverviewStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun shortcutOverviewStyle(): ShortcutOverviewStyle = ShortcutOverviewStyleKey.current.resolve(Theme.current)

internal fun defaultShortcutOverviewStyle(theme: Theme): ShortcutOverviewStyle {
    val components = theme.components
    val dialogs = components.resolve(key = DialogStyleKey, theme = theme)
    val dialog = dialogs.resolve(theme)
    val inputs = components.resolve(key = InputStyleKey, theme = theme)
    val keys = components.resolve(key = KbdStyleKey, theme = theme)
    return ShortcutOverviewStyle(
        dialog = dialog,
        search = inputs.resolve(theme),
        key = keys.resolve(theme),
        groupStyle = dialog.descriptionStyle,
        groupColor = theme.colors.mutedForeground,
        rowStyle = dialog.textStyle,
        emptyColor = theme.colors.mutedForeground,
        gap = theme.spacing(GAP_STEPS),
        rowGap = theme.spacing(2f),
        keyGap = theme.spacing(1f),
        maxHeight = theme.spacing(HEIGHT_STEPS),
        title = ShortcutTexts.overview.title.text(theme.formats),
        placeholder = ShortcutTexts.overview.search.text(theme.formats),
        globalTitle = ShortcutTexts.overview.everywhere.text(theme.formats),
        emptyText = ShortcutTexts.overview.empty.text(theme.formats),
    )
}

/**
 * The key of the styles in the component styles of a theme, named `shortcut-overview`.
 *
 * @since 1.0.0
 */
public val ShortcutOverviewStyleKey: StyleKey<ShortcutOverviewStyles> = StyleKey(
    name = "shortcut-overview",
) { _ -> ShortcutOverviewStyles.Default }
