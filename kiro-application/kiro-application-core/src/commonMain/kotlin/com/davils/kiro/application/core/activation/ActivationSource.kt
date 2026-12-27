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

package com.davils.kiro.application.core.activation

/**
 * Where an [Activation] came from.
 *
 * @since 1.0.0
 */
public enum class ActivationSource {
    /**
     * The start of this process, with the arguments it was given.
     *
     * @since 1.0.0
     */
    Launch,

    /**
     * A later start of the application that handed its arguments, files and links to this process and ended.
     *
     * @since 1.0.0
     */
    Forwarded,

    /**
     * The operating system, such as a link or a file opened with the application while it runs on macOS.
     *
     * @since 1.0.0
     */
    System,

    /**
     * A start at the login of the user, through the autostart entry of the application: that of this process, or a
     * later one that handed itself over, which brings no window to the front.
     *
     * The login item of a signed bundle on macOS 13 or later cannot carry the argument that tells such a start, so it
     * arrives as [Launch] there.
     *
     * @since 1.0.0
     */
    Autostart,
}
