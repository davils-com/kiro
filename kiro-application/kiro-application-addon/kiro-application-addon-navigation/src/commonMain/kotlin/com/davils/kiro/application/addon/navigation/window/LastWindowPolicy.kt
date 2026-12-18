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
 * What happens when the user closes the last open window, decided by the [WindowKind] of that window.
 *
 * @since 1.0.0
 */
public enum class LastWindowPolicy {
    /**
     * The application exits: the host is stopped through its coordinated shutdown.
     *
     * @since 1.0.0
     */
    Exit,

    /**
     * The application keeps running without a window, such as an application in the system tray.
     *
     * @since 1.0.0
     */
    KeepRunning,
}
