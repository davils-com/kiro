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
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the window of an application in the browser.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class BrowserInterfaceBuilder internal constructor() : ValidatingBuilder<BrowserInterfaceConfiguration>() {
    override val subject: String get() = "browser"

    /**
     * The path the application is served under, such as `/console`; empty, the default, when it is served at the root.
     * The window of the browser and the tabs it opens use it, unless the navigation names a platform of its own.
     *
     * @since 1.0.0
     */
    public var basePath: String = ""
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Where the window loads the Noto font of a script from that the fonts of the theme do not have, such as Arabic: an
     * address of HTTPS or a path of the same server, with a slash at its end, such as `/fonts/`. Below it lie the files
     * as Google Fonts names them. `null`, the default, loads nothing, so that no address of a user reaches another
     * server; such a text then needs a font in the theme that has its letters.
     *
     * @since 1.0.0
     */
    public var fallbackFonts: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The modifier of the window.
     *
     * @since 1.0.0
     */
    public var modifier: Modifier = Modifier
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): BrowserInterfaceConfiguration =
        BrowserInterfaceConfiguration(basePath = basePath, fallbackFonts = fallbackFonts, modifier = modifier)
}
