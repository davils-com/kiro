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

package com.davils.kiro.application.addon.shortcut.key

import com.davils.kiro.application.addon.shortcut.key.internal.currentPlatform

/**
 * Where an application runs, as far as its keys differ.
 *
 * @property isApple whether the primary modifier is Command and shortcuts are written with symbols.
 * @property isBrowser whether a browser hands the keys to the application and keeps some for itself.
 * @since 1.0.0
 */
public enum class KeyPlatform(public val isApple: Boolean, public val isBrowser: Boolean) {
    /**
     * A desktop application on macOS.
     *
     * @since 1.0.0
     */
    MacOs(isApple = true, isBrowser = false),

    /**
     * A desktop application on Windows or Linux.
     *
     * @since 1.0.0
     */
    Desktop(isApple = false, isBrowser = false),

    /**
     * A browser on an Apple device.
     *
     * @since 1.0.0
     */
    AppleBrowser(isApple = true, isBrowser = true),

    /**
     * A browser on any other device.
     *
     * @since 1.0.0
     */
    Browser(isApple = false, isBrowser = true),
    ;

    /**
     * Finds the platform of the application.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the platform the application runs on.
         *
         * @return the platform.
         * @since 1.0.0
         */
        public fun current(): KeyPlatform = currentPlatform()
    }
}
