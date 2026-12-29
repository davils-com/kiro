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

package com.davils.kiro.application.addon.navigation.window

/**
 * Where a window of a [WindowKind] opens, unless it is restored to the place a snapshot kept.
 *
 * @since 1.0.0
 */
public enum class WindowOrigin {
    /**
     * As [State] for the main kind, the first one of
     * [com.davils.kiro.application.addon.navigation.NavigationBuilder.windows], and as [Parent] for every other kind.
     *
     * @since 1.0.0
     */
    Automatic,

    /**
     * In the middle of the window it was opened from, whatever position its renderer names. Without an open window it
     * opens as with [State].
     *
     * @since 1.0.0
     */
    Parent,

    /**
     * At the position its renderer names, or in the middle of the screen if that names none.
     *
     * @since 1.0.0
     */
    State,
}
