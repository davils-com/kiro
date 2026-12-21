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

package com.davils.kiro.application.addon.autostart

import kotlinx.coroutines.flow.StateFlow

/**
 * The autostart of an application, the instance of the addon [Autostart].
 *
 * Thread-safe; one change runs at a time.
 *
 * @since 1.0.0
 */
public interface AutostartControl {
    /**
     * The state of the autostart, as the addon found and left the entry of the system last.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<AutostartState>

    /**
     * Keeps the wish of the user to start the application at login in the settings of the user and writes the entry.
     *
     * @return [AutostartResult.Done], or a refusal: [AutostartRefusal.Locked] when the policy locks the autostart,
     * [AutostartRefusal.Policy] when the policy disables it or an administrator manages the entry,
     * [AutostartRefusal.Unsupported] on a platform without an autostart and [AutostartRefusal.System] when the wish or
     * the entry could not be written.
     * @since 1.0.0
     */
    public suspend fun enable(): AutostartResult

    /**
     * Keeps the wish of the user not to start the application at login in the settings of the user and removes the
     * entry.
     *
     * @return [AutostartResult.Done], or a refusal as for [enable].
     * @since 1.0.0
     */
    public suspend fun disable(): AutostartResult
}
