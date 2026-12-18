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
 * How a window is placed on its screen, as part of its [WindowGeometry].
 *
 * @since 1.0.0
 */
public enum class WindowMode {
    /**
     * The window floats at its bounds.
     *
     * @since 1.0.0
     */
    Floating,

    /**
     * The window fills the work area of its screen and returns to its bounds when it is restored.
     *
     * @since 1.0.0
     */
    Maximized,

    /**
     * The window covers its screen and returns to its bounds when it leaves the full screen.
     *
     * @since 1.0.0
     */
    Fullscreen,
}
