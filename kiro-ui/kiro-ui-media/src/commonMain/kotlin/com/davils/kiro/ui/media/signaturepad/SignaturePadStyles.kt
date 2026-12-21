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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [SignaturePadStyle] of a [SignaturePad] for a theme.
 *
 * Register your own under [SignaturePadStyleKey] in the component styles of a theme to change every signature pad.
 *
 * @since 1.0.0
 */
public fun interface SignaturePadStyles {
    /**
     * Returns the style of a signature pad.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a signature pad.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SignaturePadStyle

    /**
     * Holds the default signature pad styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default signature pad styles: a raised pad with a hairline border and a line to sign on, strokes in the
         * strong content color and lengths in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: SignaturePadStyles = SignaturePadStyles(::defaultSignaturePadStyle)
    }
}

/**
 * The key of the signature pad styles in the component styles of a theme, named `signaturePad`.
 *
 * @since 1.0.0
 */
public val SignaturePadStyleKey: StyleKey<SignaturePadStyles> = StyleKey(
    name = "signaturePad",
) { _ -> SignaturePadStyles.Default }

/**
 * Returns the signature pad style of the current theme.
 *
 * @return the style that the [SignaturePadStyles] registered under [SignaturePadStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun signaturePadStyle(): SignaturePadStyle = SignaturePadStyleKey.current.resolve(theme)
