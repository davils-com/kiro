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

package com.davils.kiro.ui.components.menudock

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [MenuDock] declares its items.
 *
 * @param T the type of the values that identify the items.
 * @since 1.0.0
 */
public interface MenuDockScope<T> {
    /**
     * Declares an item of the dock, in the order of the calls.
     *
     * @param value the value that identifies the item; the dock shows it as chosen when it equals its selection.
     * @param label the label of the item, which also names it.
     * @param enabled whether the item can be chosen and focused.
     * @param icon the icon of the item.
     * @since 1.0.0
     */
    public fun item(value: T, label: String, enabled: Boolean = true, icon: @Composable () -> Unit)
}
