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

package com.davils.kiro.application.addon.navigation.theme

import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.StateFlow

/**
 * The themes the appearance can name, [com.davils.kiro.application.addon.navigation.Router.themes]: the two of Kiro,
 * those of the application and its addons, and those of the user, the machine and the administrator. Of two themes with
 * one id the one of the administrator counts, then the one of the user.
 *
 * A theme that is not there, such as one of an addon that was unloaded, leaves the theme of Kiro in place until it
 * comes back.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface ThemeCatalog {
    /**
     * The themes, those of Kiro first and the others by their names. Themes of the user are missing while the
     * administrator forbids them.
     *
     * @since 1.0.0
     */
    public val all: StateFlow<List<ThemeEntry>>

    /**
     * Returns a theme.
     *
     * @param id the id.
     * @return the theme, or `null` when there is none of this id.
     * @since 1.0.0
     */
    public fun find(id: String): ThemeEntry?

    /**
     * Returns an id no theme has yet.
     *
     * @param name the name of the theme, which the id resembles.
     * @return the id.
     * @since 1.0.0
     */
    public fun freeId(name: String): String

    /**
     * Keeps a theme of the user, a new one or a new version of one.
     *
     * @param id the id, one from [freeId] for a new theme.
     * @param scheme the colors.
     * @return whether it is kept; `false` for the id of a theme that is not the user's and while the administrator
     * forbids themes of the user.
     * @since 1.0.0
     */
    public suspend fun put(id: String, scheme: ColorScheme): Boolean

    /**
     * Deletes a theme of the user.
     *
     * @param id the id.
     * @return whether the user keeps none of this id any more; `false` for a theme that is not the user's.
     * @since 1.0.0
     */
    public suspend fun remove(id: String): Boolean
}
