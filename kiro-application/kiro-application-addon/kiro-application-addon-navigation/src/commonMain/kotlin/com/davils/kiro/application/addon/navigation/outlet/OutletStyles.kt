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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.dialog.DialogStyleKey
import com.davils.kiro.ui.components.sheet.SheetStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val SLIDE_FRACTION: Float = 0.08f

/**
 * Resolves the [OutletStyle] of an [Outlet] for a theme.
 *
 * Register your own under [OutletStyleKey] in the component styles of a theme to change every outlet.
 *
 * @since 1.0.0
 */
public fun interface OutletStyles {
    /**
     * Returns the style of an outlet.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an outlet.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): OutletStyle

    /**
     * Holds the default outlet styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default outlet styles, derived from the motion of the theme and the styles of its dialogs and sheets.
         *
         * @since 1.0.0
         */
        public val Default: OutletStyles = OutletStyles(::defaultOutletStyle)
    }
}

/**
 * Returns the outlet style of the current theme.
 *
 * @return the style that the [OutletStyles] registered under [OutletStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun outletStyle(): OutletStyle = OutletStyleKey.current.resolve(Theme.current)

internal fun defaultOutletStyle(theme: Theme): OutletStyle {
    val motion = theme.motion
    val dialogs = theme.components.resolve(key = DialogStyleKey, theme = theme)
    val sheets = theme.components.resolve(key = SheetStyleKey, theme = theme)
    return OutletStyle(
        duration = motion.durations.medium,
        easing = motion.easings.standard,
        slideFraction = SLIDE_FRACTION,
        initialAlpha = motion.overlay.initialAlpha,
        initialScale = motion.overlay.initialScale,
        overlayExit = motion.durations.medium,
        dialog = dialogs.resolve(theme),
        sheet = sheets.resolve(theme),
        isCloseButtonShown = true,
    )
}

/**
 * The key of the outlet styles in the component styles of a theme, named `outlet`.
 *
 * @since 1.0.0
 */
public val OutletStyleKey: StyleKey<OutletStyles> = StyleKey(
    name = "outlet",
) { _ -> OutletStyles.Default }
