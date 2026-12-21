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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SandboxStyle] of a [Sandbox] for a theme.
 *
 * Register your own under [SandboxStyleKey] in the component styles of a theme to change every sandbox.
 *
 * @since 1.0.0
 */
public fun interface SandboxStyles {
    /**
     * Returns the style of a sandbox.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a sandbox.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SandboxStyle

    /**
     * Holds the default sandbox styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default sandbox styles: a raised card with a hairline border, the state in a badge of its tone, the code
         * in a code block with line numbers and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: SandboxStyles = SandboxStyles(::defaultSandboxStyle)
    }
}

/**
 * The key of the sandbox styles in the component styles of a theme, named `sandbox`.
 *
 * @since 1.0.0
 */
public val SandboxStyleKey: StyleKey<SandboxStyles> = StyleKey(name = "sandbox") { _ -> SandboxStyles.Default }

/**
 * Returns the sandbox style of the current theme.
 *
 * @return the style that the [SandboxStyles] registered under [SandboxStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sandboxStyle(): SandboxStyle = SandboxStyleKey.current.resolve(theme)
