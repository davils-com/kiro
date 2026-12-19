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

package com.davils.kiro.application.addon.shortcut.keymap

import kotlinx.coroutines.flow.StateFlow

/**
 * Keeps the bindings that replace the defaults, such as the configuration of the user. An application that keeps them
 * elsewhere contributes one through [com.davils.kiro.application.addon.shortcut.ShortcutStores].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface ShortcutStore {
    /**
     * What the store holds now.
     *
     * @since 1.0.0
     */
    public val overrides: StateFlow<ShortcutOverrides>

    /**
     * Replaces the bindings of an action and shows the change in [overrides].
     *
     * @param action the id of the action.
     * @param bindings the texts of its bindings, an empty list for none, or null for the defaults.
     * @return whether the store took the change.
     * @since 1.0.0
     */
    public suspend fun change(action: String, bindings: List<String>?): Boolean
}
