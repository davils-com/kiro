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

package com.davils.kiro.application.addon.system

/**
 * What an inhibitor of the addon [System] holds off while it is held.
 *
 * @property capability what the platform must offer for it.
 * @since 1.0.0
 */
public enum class Inhibition(public val capability: SystemCapability) {
    /**
     * The system does not go to sleep.
     *
     * @since 1.0.0
     */
    Sleep(SystemCapability.InhibitSleep),

    /**
     * The session is not taken as idle, so that its idle actions, such as an idle sleep, wait.
     *
     * @since 1.0.0
     */
    Idle(SystemCapability.InhibitIdle),

    /**
     * The system waits with the shutdown or the logout and shows the reason.
     *
     * @since 1.0.0
     */
    Shutdown(SystemCapability.InhibitShutdown),

    /**
     * The display stays on.
     *
     * @since 1.0.0
     */
    Display(SystemCapability.InhibitDisplay),
}
