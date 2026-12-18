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

package com.davils.kiro.application.addon.navigation.menu

/**
 * A modifier key of a [Shortcut].
 *
 * @since 1.0.0
 */
public enum class KeyModifier {
    /**
     * The usual modifier of the platform: Command on macOS, Control elsewhere.
     *
     * @since 1.0.0
     */
    Primary,

    /**
     * Control on every platform.
     *
     * @since 1.0.0
     */
    Control,

    /**
     * Alt, Option on macOS.
     *
     * @since 1.0.0
     */
    Alt,

    /**
     * Shift.
     *
     * @since 1.0.0
     */
    Shift,

    /**
     * Meta: Command on macOS, the Windows key elsewhere.
     *
     * @since 1.0.0
     */
    Meta,
}
