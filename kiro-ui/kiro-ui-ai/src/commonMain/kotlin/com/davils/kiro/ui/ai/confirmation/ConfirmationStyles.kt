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

package com.davils.kiro.ui.ai.confirmation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ConfirmationStyle] of a [Confirmation] for a theme.
 *
 * Register your own under [ConfirmationStyleKey] in the component styles of a theme to change every confirmation.
 *
 * @since 1.0.0
 */
public fun interface ConfirmationStyles {
    /**
     * Returns the style of a confirmation.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a confirmation.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ConfirmationStyle

    /**
     * Holds the default confirmation styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default confirmation styles: a card on the raised surface with a hairline border, a shield in the warning
         * color, an outlined button to reject and a filled one to approve, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ConfirmationStyles = ConfirmationStyles(::defaultConfirmationStyle)
    }
}

/**
 * The key of the confirmation styles in the component styles of a theme, named `confirmation`.
 *
 * @since 1.0.0
 */
public val ConfirmationStyleKey: StyleKey<ConfirmationStyles> = StyleKey(
    name = "confirmation",
) { _ -> ConfirmationStyles.Default }

/**
 * Returns the confirmation style of the current theme.
 *
 * @return the style that the [ConfirmationStyles] registered under [ConfirmationStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun confirmationStyle(): ConfirmationStyle = ConfirmationStyleKey.current.resolve(theme)
