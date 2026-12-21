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

package com.davils.kiro.ui.data.keyboardtable

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [KeyboardTable] declares its shortcuts.
 *
 * @since 1.0.0
 */
public interface KeyboardTableScope {
    /**
     * Declares a shortcut, in the order of the calls.
     *
     * @param keys the names of the keys of the shortcut in the order they are pressed, such as `Ctrl` and `K`.
     * @param description says what the shortcut does.
     * @since 1.0.0
     */
    public fun shortcut(keys: List<String>, description: @Composable () -> Unit)

    /**
     * Declares a shortcut that a text describes.
     *
     * @param keys the names of the keys of the shortcut in the order they are pressed, such as `Ctrl` and `K`.
     * @param description says what the shortcut does.
     * @since 1.0.0
     */
    public fun shortcut(keys: List<String>, description: String)
}
