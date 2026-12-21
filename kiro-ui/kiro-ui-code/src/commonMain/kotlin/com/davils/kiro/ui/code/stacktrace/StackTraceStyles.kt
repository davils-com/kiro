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

package com.davils.kiro.ui.code.stacktrace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [StackTraceStyle] of a [StackTrace] for a theme.
 *
 * Register your own under [StackTraceStyleKey] in the component styles of a theme to change every stack trace.
 *
 * @since 1.0.0
 */
public fun interface StackTraceStyles {
    /**
     * Returns the style of a stack trace.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a stack trace.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): StackTraceStyle

    /**
     * Holds the default stack trace styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default stack trace styles: a raised card with a hairline border, the type of the error in the critical
         * color, the frames in the monospaced font, frames of libraries in subtle text and texts in the language of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: StackTraceStyles = StackTraceStyles(::defaultStackTraceStyle)
    }
}

/**
 * The key of the stack trace styles in the component styles of a theme, named `stack-trace`.
 *
 * @since 1.0.0
 */
public val StackTraceStyleKey: StyleKey<StackTraceStyles> = StyleKey(
    name = "stack-trace",
) { _ -> StackTraceStyles.Default }

/**
 * Returns the stack trace style of the current theme.
 *
 * @return the style that the [StackTraceStyles] registered under [StackTraceStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun stackTraceStyle(): StackTraceStyle = StackTraceStyleKey.current.resolve(theme)
