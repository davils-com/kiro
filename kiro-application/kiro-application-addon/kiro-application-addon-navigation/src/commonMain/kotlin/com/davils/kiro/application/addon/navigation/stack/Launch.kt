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

package com.davils.kiro.application.addon.navigation.stack

/**
 * How a navigation changes the stack. `popUpTo` of [NavigationOptions] applies first, except for [Reset].
 *
 * @since 1.0.0
 */
public enum class Launch {
    /**
     * Pushes a new entry on top.
     *
     * @since 1.0.0
     */
    Push,

    /**
     * Replaces the entry on top with a new one.
     *
     * @since 1.0.0
     */
    Replace,

    /**
     * Does nothing, without asking a guard, when the entry on top has the same destination and an equal route;
     * pushes a new entry otherwise.
     *
     * @since 1.0.0
     */
    SingleTop,

    /**
     * Moves the topmost entry with the same destination and an equal route to the top, without closing
     * anything and without asking a guard but those of the page it covers; pushes a new entry when there is none.
     *
     * @since 1.0.0
     */
    BringToFront,

    /**
     * Closes every entry and starts the stack anew with the new entry.
     *
     * @since 1.0.0
     */
    Reset,
}
