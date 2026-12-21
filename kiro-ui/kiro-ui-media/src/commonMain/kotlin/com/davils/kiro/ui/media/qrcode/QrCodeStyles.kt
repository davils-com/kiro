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

package com.davils.kiro.ui.media.qrcode

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [QrCodeStyle] of a [QrCode] for a theme.
 *
 * Register your own under [QrCodeStyleKey] in the component styles of a theme to change every QR code.
 *
 * @since 1.0.0
 */
public fun interface QrCodeStyles {
    /**
     * Returns the style of a QR code.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a QR code.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): QrCodeStyle

    /**
     * Holds the default QR code styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default QR code styles: square modules in the strong content color on the canvas with a quiet zone of
         * four modules, a hairline border and lengths in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: QrCodeStyles = QrCodeStyles(::defaultQrCodeStyle)
    }
}

/**
 * The key of the QR code styles in the component styles of a theme, named `qrCode`.
 *
 * @since 1.0.0
 */
public val QrCodeStyleKey: StyleKey<QrCodeStyles> = StyleKey(name = "qrCode") { _ -> QrCodeStyles.Default }

/**
 * Returns the QR code style of the current theme.
 *
 * @return the style that the [QrCodeStyles] registered under [QrCodeStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun qrCodeStyle(): QrCodeStyle = QrCodeStyleKey.current.resolve(theme)
