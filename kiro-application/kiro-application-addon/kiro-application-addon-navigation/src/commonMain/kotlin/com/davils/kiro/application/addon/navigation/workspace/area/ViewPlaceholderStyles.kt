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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.EmptyStyleKey
import com.davils.kiro.ui.components.spinner.SpinnerStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Lock
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Unplug
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val DELAY: Duration = 300.milliseconds

/**
 * Resolves the [ViewPlaceholderStyle] of a [ViewPlaceholder] for a theme.
 *
 * Register your own under [ViewPlaceholderStyleKey] in the component styles of a theme to change every placeholder.
 *
 * @since 1.0.0
 */
public fun interface ViewPlaceholderStyles {
    /**
     * Returns the style of a placeholder.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ViewPlaceholderStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the empty state and the spinner of the theme, with texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ViewPlaceholderStyles = ViewPlaceholderStyles(::defaultViewPlaceholderStyle)
    }
}

/**
 * Returns the placeholder style of the current theme.
 *
 * @return the style that the [ViewPlaceholderStyles] registered under [ViewPlaceholderStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun viewPlaceholderStyle(): ViewPlaceholderStyle = ViewPlaceholderStyleKey.current.resolve(Theme.current)

internal fun defaultViewPlaceholderStyle(theme: Theme): ViewPlaceholderStyle {
    val texts = NavigationTexts.workspace
    val formats = theme.formats
    val empties = theme.components.resolve(key = EmptyStyleKey, theme = theme)
    val spinners = theme.components.resolve(key = SpinnerStyleKey, theme = theme)
    return ViewPlaceholderStyle(
        empty = empties.resolve(theme),
        loading = spinners.resolve(theme),
        loadingDelay = DELAY,
        loadingLabel = texts.loading.text(formats),
        reloadVariant = ButtonVariant.Outline,
        reloadLabel = texts.reload.text(formats),
        missing = ViewNotice(
            icon = Lucide.Unplug,
            title = texts.missing.text(formats),
            description = texts.missingText.text(formats),
        ),
        refused = ViewNotice(
            icon = Lucide.Lock,
            title = texts.refused.text(formats),
            description = texts.refusedText.text(formats),
        ),
        failed = ViewNotice(
            icon = Lucide.CircleX,
            title = texts.failed.text(formats),
            description = texts.failedText.text(formats),
        ),
    )
}

/**
 * The key of the placeholder styles in the component styles of a theme, named `view-placeholder`.
 *
 * @since 1.0.0
 */
public val ViewPlaceholderStyleKey: StyleKey<ViewPlaceholderStyles> = StyleKey(
    name = "view-placeholder",
) { _ -> ViewPlaceholderStyles.Default }
