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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SandboxRunStyle] of a [SandboxRun] for a theme.
 *
 * Register your own under [SandboxRunStyleKey] in the component styles of a theme to change every sandbox run.
 *
 * @since 1.0.0
 */
public fun interface SandboxRunStyles {
    /**
     * Returns the style of a sandbox run.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a sandbox run.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SandboxRunStyle

    /**
     * Holds the default sandbox run styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default sandbox run styles: a raised card with a hairline border, the state in a badge of its tone, the
         * output in the monospaced font with warnings and errors in their status colors and texts in the language of
         * the theme.
         *
         * @since 1.0.0
         */
        public val Default: SandboxRunStyles = SandboxRunStyles(::defaultSandboxRunStyle)
    }
}

/**
 * The key of the sandbox run styles in the component styles of a theme, named `sandbox-run`.
 *
 * @since 1.0.0
 */
public val SandboxRunStyleKey: StyleKey<SandboxRunStyles> = StyleKey(
    name = "sandbox-run",
) { _ -> SandboxRunStyles.Default }

/**
 * Returns the sandbox run style of the current theme.
 *
 * @return the style that the [SandboxRunStyles] registered under [SandboxRunStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sandboxRunStyle(): SandboxRunStyle = SandboxRunStyleKey.current.resolve(theme)
