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
 * Keeps the place of a window beyond the life of the application, such as in a file for each project.
 *
 * It is asked once, before the window opens, and gets the place shortly after the user changed it and once more when
 * the window closes. A window that merely opened saves nothing, so that a smaller screen does not change what was kept.
 * Each call is contained and gets the time of [com.davils.kiro.application.addon.navigation.Timeouts.store]; one that
 * fails is reported and never keeps the window from opening or closing.
 *
 * @since 1.0.0
 */
public interface WindowStore {
    /**
     * Loads the place that [save] kept last. After a failure nothing is saved until the window opens again, so that a
     * place which could not be read is never replaced.
     *
     * @return the place, of which a [WindowMemory.Size] uses the size and the mode only, or `null` if there is none.
     * @since 1.0.0
     */
    public suspend fun load(): WindowGeometry?

    /**
     * Keeps [geometry], replacing what was kept before.
     *
     * @param geometry the place of the window.
     * @since 1.0.0
     */
    public suspend fun save(geometry: WindowGeometry)
}
