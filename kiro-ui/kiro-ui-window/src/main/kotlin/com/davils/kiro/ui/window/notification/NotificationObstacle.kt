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

package com.davils.kiro.ui.window.notification

/**
 * Why the notifications of the system cannot be used, so that they go through the tray instead.
 *
 * @since 1.0.0
 */
public enum class NotificationObstacle {
    /**
     * Kiro knows no notifications of this system.
     *
     * @since 1.0.0
     */
    UnknownSystem,

    /**
     * The JVM runs without `--enable-native-access`, which Kiro needs to call the system on macOS and Windows.
     *
     * @since 1.0.0
     */
    NoNativeAccess,

    /**
     * The application does not run from an application bundle, which macOS requires, as while it is developed.
     *
     * @since 1.0.0
     */
    NoBundle,

    /**
     * The desktop runs no service for notifications, it does not answer, or the native library of Kiro that speaks to
     * it is missing.
     *
     * @since 1.0.0
     */
    NoService,
}
