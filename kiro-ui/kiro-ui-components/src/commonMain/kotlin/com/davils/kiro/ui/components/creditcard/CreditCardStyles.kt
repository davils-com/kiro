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

package com.davils.kiro.ui.components.creditcard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CreditCardStyle] of a [CreditCard] for a theme.
 *
 * Register your own under [CreditCardStyleKey] in the component styles of a theme to change every credit card.
 *
 * @since 1.0.0
 */
public fun interface CreditCardStyles {
    /**
     * Returns the style of a credit card.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a credit card.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CreditCardStyle

    /**
     * Holds the default credit card styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default credit card styles: a raised surface in the proportions of a payment card with flat colors from
         * the roles, captions in the language of the theme, and a turn that becomes a cross-fade when the motion is
         * reduced.
         *
         * @since 1.0.0
         */
        public val Default: CreditCardStyles = CreditCardStyles(::defaultCreditCardStyle)
    }
}

/**
 * The key of the credit card styles in the component styles of a theme, named `credit-card`.
 *
 * @since 1.0.0
 */
public val CreditCardStyleKey: StyleKey<CreditCardStyles> = StyleKey(
    name = "credit-card",
) { _ -> CreditCardStyles.Default }

/**
 * Returns the credit card style of the current theme.
 *
 * @return the style that the [CreditCardStyles] registered under [CreditCardStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun creditCardStyle(): CreditCardStyle = CreditCardStyleKey.current.resolve(theme)
