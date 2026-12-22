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

/**
 * Why the autostart is [AutostartState.Unsupported] on this platform.
 *
 * @since 1.0.0
 */
public enum class UnsupportedReason {
    /**
     * The application named no `launcher`, which every entry but the login item of a bundle on macOS needs.
     *
     * @since 1.0.0
     */
    NoLauncher,

    /**
     * The operating system is none the addon knows.
     *
     * @since 1.0.0
     */
    Platform,

    /**
     * The addon `FileSystem` mounts no `autostart://`, such as a file system without the storage of the application.
     *
     * @since 1.0.0
     */
    NoMount,

    /**
     * The JVM runs without `--enable-native-access`, which the registry of Windows needs.
     *
     * @since 1.0.0
     */
    NativeAccess,

    /**
     * The application runs as a package of Windows, such as MSIX, whose writes to the registry are virtualized and
     * whose `StartupTask` the addon does not drive.
     *
     * @since 1.0.0
     */
    Package,

    /**
     * Flatpak runs the application, but no session bus is there to reach the background portal.
     *
     * @since 1.0.0
     */
    NoSessionBus,

    /**
     * The application runs in Flatpak and the desktop has no portal for work in the background.
     *
     * @since 1.0.0
     */
    NoPortal,
}
