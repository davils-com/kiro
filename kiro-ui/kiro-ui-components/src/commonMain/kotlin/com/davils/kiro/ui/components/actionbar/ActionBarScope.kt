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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of an [ActionBar] declares its parts, from the start of the bar to its end.
 *
 * @since 1.0.0
 */
public interface ActionBarScope {
    /**
     * Declares the text that says how many things are selected, an [ActionBarSelection].
     *
     * @param count how many things are selected.
     * @since 1.0.0
     */
    public fun selection(count: Int)

    /**
     * Declares a part that only shows something, such as a text of its own; the arrow keys pass it by.
     *
     * @param content the part.
     * @since 1.0.0
     */
    public fun content(content: @Composable () -> Unit)

    /**
     * Declares an action of the bar, one stop of the arrow keys.
     *
     * @param enabled whether the action can take the focus; give it the value its button is enabled with.
     * @param content the action, an ordinary button.
     * @since 1.0.0
     */
    public fun action(enabled: Boolean = true, content: @Composable () -> Unit)

    /**
     * Declares a fine line that sets two groups of parts apart, an [ActionBarSeparator].
     *
     * @since 1.0.0
     */
    public fun separator()

    /**
     * Declares the button that closes the bar, one stop of the arrow keys.
     *
     * @param content the button, which is handed the `onClose` of the bar, or `null` for an [ActionBarClose].
     * @since 1.0.0
     */
    public fun close(content: (@Composable (onClose: () -> Unit) -> Unit)? = null)
}
