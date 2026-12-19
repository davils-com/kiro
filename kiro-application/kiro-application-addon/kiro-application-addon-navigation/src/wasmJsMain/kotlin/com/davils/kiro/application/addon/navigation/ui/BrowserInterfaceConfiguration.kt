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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.ui.internal.isBasePath
import com.davils.kiro.application.addon.navigation.ui.internal.isFontAddress
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of an application in the browser, as [BrowserInterfaceBuilder] describes it.
 *
 * Immutable.
 *
 * @property basePath the path the application is served under; empty at the root.
 * @property fallbackFonts where the fonts of further scripts are loaded from, or `null` for nowhere.
 * @param modifier the modifier of the window.
 * @since 1.0.0
 */
public class BrowserInterfaceConfiguration internal constructor(
    public val basePath: String,
    public val fallbackFonts: String?,
    internal val modifier: Modifier,
) : Validatable {
    override fun ValidationScope.validate() {
        if (!isBasePath(basePath)) {
            fail(
                ::basePath,
                "must be empty or a path such as /console without a slash at its end",
                ViolationCodes.INVALID_BASE_PATH,
            )
        }
        if (!isFontAddress(fallbackFonts)) {
            fail(
                ::fallbackFonts,
                "must be an address of HTTPS or a path, with a slash at its end, such as /fonts/",
                ViolationCodes.INVALID_FONT_ADDRESS,
            )
        }
    }

    /**
     * Shows the path and where fonts come from.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "BrowserInterfaceConfiguration(basePath=$basePath, " +
        "fallbackFonts=${fallbackFonts ?: "none"})"
}
