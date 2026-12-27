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

package com.davils.kiro.ui.components.dock

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [Dock] declares its items.
 *
 * @since 1.0.0
 */
public interface DockScope {
    /**
     * Declares an item of the dock, in the order of the calls.
     *
     * @param label the name of the item, shown beside it while the pointer or the keyboard is on it and said by a
     * screen reader.
     * @param onClick called when the item is pressed.
     * @param isActive whether the item is marked with a dot, such as an application that runs.
     * @param enabled whether the item can be pressed and focused.
     * @param key identifies the item among the others while they change, or `null` to go by its label.
     * @param icon the icon of the item, which grows with it; give it no description, the label names the item.
     * @since 1.0.0
     */
    public fun item(
        label: String,
        onClick: () -> Unit,
        isActive: Boolean = false,
        enabled: Boolean = true,
        key: Any? = null,
        icon: @Composable () -> Unit,
    )

    /**
     * Declares a fine line that sets two groups of items apart.
     *
     * @since 1.0.0
     */
    public fun separator()
}
