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
 * Keeps the themes of the user and hands out those of the machine and of the administrator, for the extension point
 * `ThemeStores`. The addon `Config` brings one that keeps a file for each theme.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface ThemeStore {
    /**
     * The kept themes, each id once.
     *
     * @since 1.0.0
     */
    public val all: StateFlow<List<ThemeEntry>>

    /**
     * The ids of themes that are kept but cannot be read, such as after a mistake in their text. No new theme gets one
     * of them.
     *
     * @since 1.0.0
     */
    public val refused: Set<String> get() = emptySet()

    /**
     * Keeps a theme of the user, a new one or a new version of one.
     *
     * @param id the id, a lower-case kebab name.
     * @param scheme the colors.
     * @return whether it is kept.
     * @since 1.0.0
     */
    public suspend fun put(id: String, scheme: ColorScheme): Boolean

    /**
     * Deletes a theme of the user.
     *
     * @param id the id.
     * @return whether the user keeps none of this id any more.
     * @since 1.0.0
     */
    public suspend fun remove(id: String): Boolean
}
